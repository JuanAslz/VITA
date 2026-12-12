package com.vita.progreso;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Registro de peso en una fecha (uno por día por usuario). */
@Entity
@Table(name = "registro_peso",
       uniqueConstraints = @UniqueConstraint(columnNames = {"codigo_usuario", "fecha"}))
public class RegistroPeso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false)
    private LocalDate fecha;

    private double kg;

    public RegistroPeso() { }

    public RegistroPeso(String codigoUsuario, LocalDate fecha, double kg) {
        this.codigoUsuario = codigoUsuario; this.fecha = fecha; this.kg = kg;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public LocalDate getFecha() { return fecha; }
    public double getKg() { return kg; }
    public void setKg(double kg) { this.kg = kg; }
}
