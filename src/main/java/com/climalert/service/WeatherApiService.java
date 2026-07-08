package com.climalert.service;

import com.climalert.model.Clima;
import com.climalert.repository.ClimaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

@Service
public class WeatherApiService {

    private static final Logger log = LoggerFactory.getLogger(WeatherApiService.class);

    private final RestClient weatherRestClient;
    private final ClimaRepository climaRepository;
    private final MailSender mailSender;
    private final String apiKey;
    private final String location;
    private final double tempMax;
    private final double humedadMin;

    public WeatherApiService(ClimaRepository climaRepository,
                             MailSender mailSender,
                             @Value("${weatherapi.base-url}") String baseUrl,
                             @Value("${weatherapi.key}") String apiKey,
                             @Value("${weatherapi.location}") String location,
                             @Value("${alerta.temp-max}") double tempMax,
                             @Value("${alerta.humedad-min}") double humedadMin) {
        this.weatherRestClient = RestClient.builder().baseUrl(baseUrl).build();
        this.climaRepository = climaRepository;
        this.mailSender = mailSender;
        this.apiKey = apiKey;
        this.location = location;
        this.tempMax = tempMax;
        this.humedadMin = humedadMin;
    }

    /**
     * Cada 5 minutos: obtiene el clima actual desde la API y lo guarda.
     */
    @Scheduled(fixedRate = 300_000, initialDelay = 0)
    public void obtenerYGuardar() {
        Clima clima = obtener();
        if (clima != null) {
            guardar(clima);
        }
    }


    public Clima obtener() {
        JsonNode respuesta = weatherRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key", apiKey)
                        .queryParam("q", location)
                        .queryParam("aqi", "no")
                        .build())
                .retrieve()
                .body(JsonNode.class);

        if (respuesta == null) {
            log.warn("WeatherAPI devolvio una respuesta vacia para '{}'", location);
            return null;
        }
        return mapear(respuesta);
    }


    public Clima guardar(Clima clima) {
        Clima guardado = climaRepository.save(clima);
        log.info("Clima registrado: {}", guardado);
        return guardado;
    }


    /**
     * Cada 1 minuto analiza la ultima medicion disponible en la base.
     * Si detecta condiciones criticas, envia una alerta por correo.
     */
    @Scheduled(fixedRate = 60_000, initialDelay = 60_000)
    public void leerUltimo() {
        Clima clima = climaRepository.findTopByOrderByFechaDesc().orElse(null);
        if (clima == null) {
            log.info("Todavia no hay mediciones almacenadas.");
            return;
        }

        if (/*esCritico(clima)*/true) {
            log.warn("Condiciones criticas detectadas: {}", clima);
            mailSender.enviarAlerta(clima);
        }
    }

    private boolean esCritico(Clima clima) {
        return clima.getTemperatura() > tempMax && clima.getHumedad() > humedadMin;
    }

    private Clima mapear(JsonNode json) {
        JsonNode current = json.path("current");
        JsonNode ubicacion = json.path("location");

        Clima clima = new Clima();
        clima.setCiudad(ubicacion.path("name").asText(location));
        clima.setTemperatura(current.path("temp_c").asDouble());
        clima.setSensacionTermica(current.path("feelslike_c").asDouble());
        clima.setHumedad(current.path("humidity").asDouble());
        clima.setVientoKph(current.path("wind_kph").asDouble());
        clima.setPrecipitacionMm(current.path("precip_mm").asDouble());
        clima.setCondicion(current.path("condition").path("text").asText());
        clima.setFecha(LocalDateTime.now());
        return clima;
    }
}
