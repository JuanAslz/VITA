package com.vita.nutricion;

import jakarta.persistence.Embeddable;

/** Un alimento dentro de una comida registrada (snapshot nombre + gramos). */
@Embeddable
public class ItemComida {
    private String nombre;
    private double gramos;

    public ItemComida() { }

    public ItemComida(String nombre, double gramos) {
        this.nombre = nombre;
        this.gramos = gramos;
    }

    public String getNombre() { return nombre; }
    public double getGramos() { return gramos; }
}
