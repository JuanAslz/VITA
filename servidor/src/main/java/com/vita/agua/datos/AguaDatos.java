package com.vita.agua.datos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public final class AguaDatos {
    private AguaDatos() { }

    public record EntradaDto(Long id, int ml, String hora) { }

    public record SolicitudAgregarAgua(
            @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
            @Positive(message = "Debe ser mayor que 0") @Max(value = 5000, message = "Máximo 5000 ml") int ml,
            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:MM") String hora) { }

    public record AguaDiaDto(LocalDate fecha, int totalMl, List<EntradaDto> entradas) { }
}
