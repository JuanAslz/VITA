package com.vita.entrenamiento;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Sesión de entreno de un día concreto. */
@Entity
@Table(name = "sesion_entreno",
       uniqueConstraints = @UniqueConstraint(columnNames = {"codigo_usuario", "fecha"}))
public class SesionEntreno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "dia_id")
    private String diaId;

    private boolean hecho = false;

    @OneToMany(mappedBy = "sesion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegistroSerie> seriesRegistradas = new ArrayList<>();

    public SesionEntreno() { }

    public SesionEntreno(String codigoUsuario, LocalDate fecha, String diaId) {
        this.codigoUsuario = codigoUsuario; this.fecha = fecha; this.diaId = diaId;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public LocalDate getFecha() { return fecha; }
    public String getDiaId() { return diaId; }
    public void setDiaId(String diaId) { this.diaId = diaId; }
    public boolean isHecho() { return hecho; }
    public void setHecho(boolean hecho) { this.hecho = hecho; }
    public List<RegistroSerie> getSeriesRegistradas() { return seriesRegistradas; }
}
