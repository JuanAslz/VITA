package com.vita.cita;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Odontólogo del consultorio (tabla relacionada). */
@Entity
@Table(name = "odontologo")
public class Odontologo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(name = "valor_consulta", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorConsulta;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getValorConsulta() { return valorConsulta; }
}
