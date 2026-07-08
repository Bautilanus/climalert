package com.climalert.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "clima")
public class Clima {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ciudad;
    private Double temperatura;
    private Double sensacionTermica;
    private Double humedad;
    private Double vientoKph;
    private Double precipitacionMm;
    private String condicion;
    private LocalDateTime fecha;

    public Clima() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    public Double getSensacionTermica() {
        return sensacionTermica;
    }

    public void setSensacionTermica(Double sensacionTermica) {
        this.sensacionTermica = sensacionTermica;
    }

    public Double getHumedad() {
        return humedad;
    }

    public void setHumedad(Double humedad) {
        this.humedad = humedad;
    }

    public Double getVientoKph() {
        return vientoKph;
    }

    public void setVientoKph(Double vientoKph) {
        this.vientoKph = vientoKph;
    }

    public Double getPrecipitacionMm() {
        return precipitacionMm;
    }

    public void setPrecipitacionMm(Double precipitacionMm) {
        this.precipitacionMm = precipitacionMm;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        this.condicion = condicion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    @Override
    public String toString() {
        return "Clima{" +
                "id=" + id +
                ", ciudad='" + ciudad + '\'' +
                ", temperatura=" + temperatura +
                ", sensacionTermica=" + sensacionTermica +
                ", humedad=" + humedad +
                ", vientoKph=" + vientoKph +
                ", precipitacionMm=" + precipitacionMm +
                ", condicion='" + condicion + '\'' +
                ", fecha=" + fecha +
                '}';
    }
}
