package com.vita.nutricion;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Receta (ecuatoriana) con ingredientes; los macros se calculan en el servicio. */
@Entity
@Table(name = "receta")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private int porciones = 1;

    @ElementCollection
    @CollectionTable(name = "receta_ingrediente", joinColumns = @JoinColumn(name = "receta_id"))
    private List<IngredienteReceta> ingredientes = new ArrayList<>();

    public Receta() { }

    public Receta(String nombre, int porciones) {
        this.nombre = nombre;
        this.porciones = porciones;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getPorciones() { return porciones; }
    public List<IngredienteReceta> getIngredientes() { return ingredientes; }
    public void addIngrediente(IngredienteReceta i) { this.ingredientes.add(i); }
}
