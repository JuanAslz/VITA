package com.vita.nutricion.datos;

import java.util.List;

public record RecetaDto(Long id, String nombre, int porciones,
                        int kcal, double proteina, double carbohidratos, double grasa,
                        List<Ingrediente> ingredientes) {
    public record Ingrediente(Long alimentoId, String nombre, double gramos, String nota) { }
}
