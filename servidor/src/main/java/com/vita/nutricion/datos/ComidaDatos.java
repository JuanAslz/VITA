package com.vita.nutricion.datos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/** DTOs del registro de comidas (varios records públicos relacionados). */
public final class ComidaDatos {
    private ComidaDatos() { }

    private static final String HORA = "^([01]\\d|2[0-3]):[0-5]\\d$";

    public record ItemDto(
            @NotBlank(message = "Escribe el alimento") @Size(max = 80, message = "Máximo 80 caracteres") String nombre,
            @Positive(message = "Debe ser mayor que 0") @Max(value = 5000, message = "Máximo 5000 g") double gramos) { }

    public record RanuraComidaDto(Long id, String claveRanura, String nombre, String hora, int orden) { }

    public record RegistroComidaDto(Long id, LocalDate fecha, String claveRanura, String nombre,
                                    int kcal, double proteina, double carbohidratos, double grasa,
                                    boolean estimado, String hora, List<ItemDto> items) { }

    public record SolicitudCrearComida(
            @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
            @NotBlank(message = "Elige la comida") @Pattern(regexp = "^c[1-5]$", message = "Comida no válida") String claveRanura,
            @NotBlank(message = "Escribe un nombre") @Size(max = 60, message = "Máximo 60 caracteres") String nombre,
            boolean estimado,
            @Pattern(regexp = HORA, message = "Usa el formato HH:MM") String hora,
            @Valid @Size(max = 30, message = "Máximo 30 alimentos") List<ItemDto> items,
            @PositiveOrZero(message = "No puede ser negativo") @Max(value = 6000, message = "Máximo 6000 kcal") Integer kcal,
            @PositiveOrZero(message = "No puede ser negativo") @Max(value = 1000, message = "Valor muy alto") Double proteina,
            @PositiveOrZero(message = "No puede ser negativo") @Max(value = 1000, message = "Valor muy alto") Double carbohidratos,
            @PositiveOrZero(message = "No puede ser negativo") @Max(value = 1000, message = "Valor muy alto") Double grasa) { }

    public record EntradaRanura(
            @Pattern(regexp = "^c[1-5]$") String claveRanura,
            @NotBlank @Size(max = 30) String nombre,
            @NotBlank @Pattern(regexp = HORA, message = "Usa el formato HH:MM") String hora,
            @Min(0) @Max(4) int orden) { }

    public record SolicitudActualizarRanuras(@NotNull @Valid List<EntradaRanura> ranuras) { }

    public record ResumenNutricionDto(LocalDate fecha, int kcal, double proteina, double carbohidratos,
                                      double grasa, int comidasRegistradas) { }
}
