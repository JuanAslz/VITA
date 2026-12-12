package com.vita.nutricion;

import jakarta.persistence.Embeddable;

/** Ingrediente de una receta: referencia al alimento y gramaje con medida casera. */
@Embeddable
public class IngredienteReceta {

    private Long alimentoId;
    private String nombre;
    private double gramos;
    private String nota;

    public IngredienteReceta() { }

    public IngredienteReceta(Long alimentoId, String nombre, double gramos, String nota) {
        this.alimentoId = alimentoId;
        this.nombre = nombre;
        this.gramos = gramos;
        this.nota = nota;
    }

    public Long getAlimentoId() { return alimentoId; }
    public String getNombre() { return nombre; }
    public double getGramos() { return gramos; }
    public String getNota() { return nota; }
}
