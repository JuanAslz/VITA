package com.vita.notificaciones;

import jakarta.persistence.*;

/** Suscripción Web Push de un dispositivo. */
@Entity
@Table(name = "suscripcion_push",
       uniqueConstraints = @UniqueConstraint(columnNames = "endpoint"))
public class SuscripcionPush {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false, length = 1000)
    private String endpoint;

    @Column(length = 500)
    private String p256dh;

    @Column(length = 500)
    private String auth;

    public SuscripcionPush() { }

    public SuscripcionPush(String codigoUsuario, String endpoint, String p256dh, String auth) {
        this.codigoUsuario = codigoUsuario; this.endpoint = endpoint; this.p256dh = p256dh; this.auth = auth;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public String getEndpoint() { return endpoint; }
    public String getP256dh() { return p256dh; }
    public String getAuth() { return auth; }
}
