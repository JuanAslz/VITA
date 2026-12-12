package com.vita.nutricion;

import jakarta.persistence.*;

/** Una de las 5 comidas del día, con nombre y hora editables. */
@Entity
@Table(name = "ranura_comida")
public class RanuraComida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(name = "clave_ranura", nullable = false)
    private String claveRanura;   // c1..c5

    private String nombre;
    private String hora;      // "HH:mm"
    private int orden;

    public RanuraComida() { }

    public RanuraComida(String codigoUsuario, String claveRanura, String nombre, String hora, int orden) {
        this.codigoUsuario = codigoUsuario;
        this.claveRanura = claveRanura;
        this.nombre = nombre;
        this.hora = hora;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public String getClaveRanura() { return claveRanura; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
}
