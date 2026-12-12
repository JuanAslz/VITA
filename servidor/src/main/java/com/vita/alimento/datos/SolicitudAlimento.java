package com.vita.alimento.datos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Datos que llegan para crear o editar un alimento (REST y SOAP usan este mismo DTO).
 * Los mensajes salen tal cual debajo de cada campo en el formulario.
 */
public record SolicitudAlimento(

        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^ALI-\\d{3,6}$", message = "Usa el formato ALI-000 (3 a 6 dígitos)")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 80, message = "Entre 2 y 80 caracteres")
        String nombre,

        @NotNull(message = "Elige una categoría")
        @Positive(message = "Elige una categoría")
        Long categoriaId,

        @NotNull(message = "Las kcal son obligatorias")
        @DecimalMin(value = "0", message = "No puede ser negativo")
        @DecimalMax(value = "900", message = "Máximo 900 kcal por 100 g")
        @Digits(integer = 3, fraction = 1, message = "Máximo un decimal")
        BigDecimal kcal,

        @NotNull(message = "La proteína es obligatoria")
        @DecimalMin(value = "0", message = "No puede ser negativo")
        @DecimalMax(value = "100", message = "Máximo 100 g")
        @Digits(integer = 3, fraction = 1, message = "Máximo un decimal")
        BigDecimal proteina,

        @NotNull(message = "Los carbohidratos son obligatorios")
        @DecimalMin(value = "0", message = "No puede ser negativo")
        @DecimalMax(value = "100", message = "Máximo 100 g")
        @Digits(integer = 3, fraction = 1, message = "Máximo un decimal")
        BigDecimal carbohidratos,

        @NotNull(message = "La grasa es obligatoria")
        @DecimalMin(value = "0", message = "No puede ser negativo")
        @DecimalMax(value = "100", message = "Máximo 100 g")
        @Digits(integer = 3, fraction = 1, message = "Máximo un decimal")
        BigDecimal grasa,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "No puede ser negativo")
        @DecimalMax(value = "9999.99", message = "Máximo 9999.99")
        @Digits(integer = 8, fraction = 2, message = "Máximo dos decimales")
        BigDecimal precioReferencial) {

    /** Regla entre campos: en 100 g no puede haber más de 100 g de macronutrientes. */
    @JsonIgnore
    @AssertTrue(message = "Proteína, carbohidratos y grasa no pueden sumar más de 100 g")
    public boolean isMacrosCoherentes() {
        if (proteina == null || carbohidratos == null || grasa == null) return true;
        return proteina.add(carbohidratos).add(grasa).compareTo(BigDecimal.valueOf(100)) <= 0;
    }
}
