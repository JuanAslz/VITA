package com.vita.entrenamiento;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Reasignación manual: qué rutina se hace en una fecha (función "mover entreno"). */
@Entity
@Table(name = "plan_dia",
       uniqueConstraints = @UniqueConstraint(columnNames = {"codigo_usuario", "fecha"}))
public class PlanDia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "dia_id", nullable = false)
    private String diaId;

    public PlanDia() { }

    public PlanDia(String codigoUsuario, LocalDate fecha, String diaId) {
        this.codigoUsuario = codigoUsuario; this.fecha = fecha; this.diaId = diaId;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public LocalDate getFecha() { return fecha; }
    public String getDiaId() { return diaId; }
    public void setDiaId(String diaId) { this.diaId = diaId; }
}
