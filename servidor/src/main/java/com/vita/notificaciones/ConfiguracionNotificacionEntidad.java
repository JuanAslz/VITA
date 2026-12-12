package com.vita.notificaciones;

import jakarta.persistence.*;

/** Configuración de notificaciones del usuario (guardada como JSON). */
@Entity
@Table(name = "configuracion_notificacion",
       uniqueConstraints = @UniqueConstraint(columnNames = "codigo_usuario"))
public class ConfiguracionNotificacionEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(columnDefinition = "text")
    private String configuracion;

    public ConfiguracionNotificacionEntidad() { }

    public ConfiguracionNotificacionEntidad(String codigoUsuario, String configuracion) {
        this.codigoUsuario = codigoUsuario; this.configuracion = configuracion;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public String getConfiguracion() { return configuracion; }
    public void setConfiguracion(String configuracion) { this.configuracion = configuracion; }
}
