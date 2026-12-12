package com.vita.alimento.datos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Lo que la API devuelve de un alimento (incluye la categoría relacionada y el origen). */
public record RespuestaAlimento(
        Long id,
        String codigo,
        String nombre,
        Long categoriaId,
        String categoriaNombre,
        BigDecimal kcal,
        BigDecimal proteina,
        BigDecimal carbohidratos,
        BigDecimal grasa,
        BigDecimal precioReferencial,
        String origen,
        LocalDateTime creadoEn,
        LocalDateTime actualizadoEn) { }
