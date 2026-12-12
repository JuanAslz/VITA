package com.vita.entrenamiento;

import jakarta.persistence.*;

/** Una serie registrada de un ejercicio dentro de una sesión. */
@Entity
@Table(name = "registro_serie")
public class RegistroSerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sesion_id")
    private SesionEntreno sesion;

    @Column(name = "clave_ejercicio", nullable = false)
    private String claveEjercicio;

    private int serie;
    private Double kg;
    private Integer reps;

    public RegistroSerie() { }

    public RegistroSerie(SesionEntreno sesion, String claveEjercicio, int serie, Double kg, Integer reps) {
        this.sesion = sesion; this.claveEjercicio = claveEjercicio; this.serie = serie; this.kg = kg; this.reps = reps;
    }

    public Long getId() { return id; }
    public SesionEntreno getSesion() { return sesion; }
    public void setSesion(SesionEntreno sesion) { this.sesion = sesion; }
    public String getClaveEjercicio() { return claveEjercicio; }
    public int getSerie() { return serie; }
    public Double getKg() { return kg; }
    public Integer getReps() { return reps; }
}
