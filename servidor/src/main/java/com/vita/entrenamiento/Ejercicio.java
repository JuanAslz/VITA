package com.vita.entrenamiento;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Ejercicio del catálogo del programa (seeded). Basado en recomendaciones del ACSM. */
@Entity
@Table(name = "ejercicio")
public class Ejercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dia_id", nullable = false)
    private String diaId;        // lunes..viernes

    @Column(name = "clave_ejercicio", nullable = false)
    private String claveEjercicio;        // identificador estable (prensa, press-banca, ...)

    private int orden;
    private String nombre;
    private String grupo;
    @Column(length = 1000)
    private String tecnica;
    private String series;
    private String reps;
    private String descanso;
    @Column(length = 1000)
    private String casa;

    @ElementCollection
    @CollectionTable(name = "ejercicio_sustitucion", joinColumns = @JoinColumn(name = "ejercicio_id"))
    @Column(name = "sustitucion", length = 300)
    private List<String> sustituciones = new ArrayList<>();

    public Ejercicio() { }

    public Ejercicio(String diaId, String claveEjercicio, int orden, String nombre, String grupo,
                    String tecnica, String series, String reps, String descanso, String casa,
                    List<String> sustituciones) {
        this.diaId = diaId; this.claveEjercicio = claveEjercicio; this.orden = orden; this.nombre = nombre;
        this.grupo = grupo; this.tecnica = tecnica; this.series = series; this.reps = reps;
        this.descanso = descanso; this.casa = casa; this.sustituciones = sustituciones;
    }

    public Long getId() { return id; }
    public String getDiaId() { return diaId; }
    public String getClaveEjercicio() { return claveEjercicio; }
    public int getOrden() { return orden; }
    public String getNombre() { return nombre; }
    public String getGrupo() { return grupo; }
    public String getTecnica() { return tecnica; }
    public String getSeries() { return series; }
    public String getReps() { return reps; }
    public String getDescanso() { return descanso; }
    public String getCasa() { return casa; }
    public List<String> getSustituciones() { return sustituciones; }
}
