package com.climalert.service;

import com.climalert.model.Clima;
import com.mailersend.sdk.MailerSend;
import com.mailersend.sdk.MailerSendResponse;
import com.mailersend.sdk.emails.Email;
import com.mailersend.sdk.exceptions.MailerSendException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;

@Service
public class MailSender {

    private static final Logger log = LoggerFactory.getLogger(MailSender.class);

    private final String token;
    private final String from;
    private final String fromName;
    // Destinatarios definidos en application.properties (mail1, mail2, mail3).
    private final String[] destinatarios;

    public MailSender(@Value("${mailersend.token}") String token,
                      @Value("${mailersend.from}") String from,
                      @Value("${mailersend.from-name}") String fromName,
                      @Value("${mail1}") String mail1,
                      @Value("${mail2}") String mail2,
                      @Value("${mail3}") String mail3) {
        this.token = token;
        this.from = from;
        this.fromName = fromName;
        // Se eliminan duplicados: MailerSend rechaza destinatarios repetidos.
        this.destinatarios = new LinkedHashSet<>(List.of(mail1, mail2, mail3))
                .toArray(new String[0]);
    }

    public void enviarAlerta(Clima clima) {
        Email email = new Email();
        email.setFrom(fromName, from);
        for (String destinatario : destinatarios) {
            email.addRecipient(destinatario, destinatario);
        }
        email.setSubject("Alerta meteorologica - " + clima.getCiudad());
        email.setPlain(detalle(clima));

        MailerSend ms = new MailerSend();
        ms.setToken(token);

        try {
            MailerSendResponse response = ms.emails().send(email);
            log.info("Alerta enviada (messageId={})", response.messageId);
        } catch (MailerSendException e) {
            log.error("No se pudo enviar la alerta meteorologica", e);
        }
    }

    private String detalle(Clima clima) {
        return "Se detectaron condiciones climaticas criticas.\n\n" +
                "Ciudad: " + clima.getCiudad() + "\n" +
                "Fecha: " + clima.getFecha() + "\n" +
                "Condicion: " + clima.getCondicion() + "\n" +
                "Temperatura: " + clima.getTemperatura() + " C\n" +
                "Sensacion termica: " + clima.getSensacionTermica() + " C\n" +
                "Humedad: " + clima.getHumedad() + " %\n" +
                "Viento: " + clima.getVientoKph() + " km/h\n" +
                "Precipitacion: " + clima.getPrecipitacionMm() + " mm\n";
    }
}
