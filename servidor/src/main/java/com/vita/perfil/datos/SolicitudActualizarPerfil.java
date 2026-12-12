package com.vita.perfil.datos;

import jakarta.validation.constraints.*;

/** Datos que el frontend envía para actualizar el perfil. */
public class SolicitudActualizarPerfil {
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String nombre;
    @Pattern(regexp = "^[hm]$", message = "Elige h o m")
    private String sexo;
    @Pattern(regexp = "^(sedentaria|ligera|moderada|alta|muy-alta)$", message = "Actividad no válida")
    private String actividad;
    @Min(value = 10, message = "Mínimo 10 años") @Max(value = 100, message = "Máximo 100 años")
    private Integer edad;
    @Min(value = 100, message = "Mínimo 100 cm") @Max(value = 230, message = "Máximo 230 cm")
    private Integer alturaCm;
    @DecimalMin(value = "20", message = "Mínimo 20 kg") @DecimalMax(value = "400", message = "Máximo 400 kg")
    private Double pesoKg;
    @DecimalMin(value = "20", message = "Mínimo 20 kg") @DecimalMax(value = "400", message = "Máximo 400 kg")
    private Double metaKg;
    @Min(value = 500, message = "Mínimo 500 ml") @Max(value = 10000, message = "Máximo 10000 ml")
    private Integer metaAguaMl;
    private Boolean confirmado;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public String getActividad() { return actividad; }
    public void setActividad(String actividad) { this.actividad = actividad; }
    public Integer getEdad() { return edad; }
    public void setEdad(Integer edad) { this.edad = edad; }
    public Integer getAlturaCm() { return alturaCm; }
    public void setAlturaCm(Integer alturaCm) { this.alturaCm = alturaCm; }
    public Double getPesoKg() { return pesoKg; }
    public void setPesoKg(Double pesoKg) { this.pesoKg = pesoKg; }
    public Double getMetaKg() { return metaKg; }
    public void setMetaKg(Double metaKg) { this.metaKg = metaKg; }
    public Integer getMetaAguaMl() { return metaAguaMl; }
    public void setMetaAguaMl(Integer metaAguaMl) { this.metaAguaMl = metaAguaMl; }
    public Boolean getConfirmado() { return confirmado; }
    public void setConfirmado(Boolean confirmado) { this.confirmado = confirmado; }
}
