package com.vita.progreso.datos;

import com.vita.entrenamiento.datos.EntrenamientoDatos.SerieCargaDto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public final class ProgresoDatos {
    private ProgresoDatos() { }

    public record PesoDto(Long id, LocalDate fecha, double kg) { }

    public record SolicitudAgregarPeso(
            @NotNull(message = "La fecha es obligatoria") @PastOrPresent(message = "No puede ser una fecha futura") LocalDate fecha,
            @DecimalMin(value = "20", message = "Mínimo 20 kg") @DecimalMax(value = "400", message = "Máximo 400 kg") double kg) { }

    public record ResumenProgresoDto(Double kgActual, LocalDate fechaActual, Double metaKg, Double aLaMeta,
                              long sesionesUltimas4Semanas, List<PesoDto> pesos, List<SerieCargaDto> cargas) { }
}
