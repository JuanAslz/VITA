package com.vita.perfil;

import jakarta.persistence.*;

/** Datos personales y metas del usuario (identificado por su código). */
@Entity
@Table(name = "perfil", uniqueConstraints = @UniqueConstraint(columnNames = "codigo_usuario"))
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    private String nombre;
    private String sexo;          // "h" | "m"
    private String actividad;     // sedentaria | ligera | moderada | alta | muy-alta
    private Integer edad;
    private Integer alturaCm;
    private Double pesoKg;
    private Double metaKg;
    private Integer metaAguaMl = 2500;
    private boolean confirmado = false;

    public Perfil() { }

    public Perfil(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public void setCodigoUsuario(String codigoUsuario) { this.codigoUsuario = codigoUsuario; }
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
    public boolean isConfirmado() { return confirmado; }
    public void setConfirmado(boolean confirmado) { this.confirmado = confirmado; }
}
