package com.vita.nutricion;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Una comida registrada en un día. */
@Entity
@Table(name = "registro_comida", indexes = @Index(name = "idx_meal_user_fecha", columnList = "codigo_usuario,fecha"))
public class RegistroComida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_usuario", nullable = false)
    private String codigoUsuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "clave_ranura")
    private String claveRanura;

    private String nombre;
    private int kcal;
    private double proteina;
    private double carbohidratos;
    private double grasa;
    private boolean estimado;
    private String hora;

    @ElementCollection
    @CollectionTable(name = "registro_comida_item", joinColumns = @JoinColumn(name = "registro_comida_id"))
    private List<ItemComida> items = new ArrayList<>();

    public RegistroComida() { }

    public Long getId() { return id; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public void setCodigoUsuario(String codigoUsuario) { this.codigoUsuario = codigoUsuario; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getClaveRanura() { return claveRanura; }
    public void setClaveRanura(String claveRanura) { this.claveRanura = claveRanura; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getKcal() { return kcal; }
    public void setKcal(int kcal) { this.kcal = kcal; }
    public double getProteina() { return proteina; }
    public void setProteina(double proteina) { this.proteina = proteina; }
    public double getCarbohidratos() { return carbohidratos; }
    public void setCarbohidratos(double carbohidratos) { this.carbohidratos = carbohidratos; }
    public double getGrasa() { return grasa; }
    public void setGrasa(double grasa) { this.grasa = grasa; }
    public boolean isEstimado() { return estimado; }
    public void setEstimado(boolean estimado) { this.estimado = estimado; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
    public List<ItemComida> getItems() { return items; }
    public void setItems(List<ItemComida> items) { this.items = items; }
}
