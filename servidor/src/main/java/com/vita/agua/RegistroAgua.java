package com.vita.agua;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Un registro de agua (ml) en una fecha. */
@Entity
@Table(name = "registro_agua", indexes = @Index(name = "idx_water_user_fecha", columnList = "codigo_usuario,fecha"))
public class RegistroAgua {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false)
    private LocalDate fecha;

    private int ml;
    private String hora;

    public RegistroAgua() { }

    public RegistroAgua(String codigoUsuario, LocalDate fecha, int ml, String hora) {
        this.codigoUsuario = codigoUsuario; this.fecha = fecha; this.ml = ml; this.hora = hora;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public LocalDate getFecha() { return fecha; }
    public int getMl() { return ml; }
    public String getHora() { return hora; }
}
