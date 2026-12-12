package com.vita.entrenamiento.datos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** DTOs del dominio entreno. */
public final class EntrenamientoDatos {
    private EntrenamientoDatos() { }

    public record SerieDto(int serie, Double kg, Integer reps) { }

    public record EjercicioDto(String claveEjercicio, String nombre, String grupo, String tecnica,
                              String series, String reps, String descanso, String casa,
                              List<String> sustituciones) { }

    public record DiaDto(String diaId, String nombre, String tipo, String foco,
                         List<EjercicioDto> ejercicios) { }

    public record SesionDto(LocalDate fecha, String diaId, String nombre, boolean hecho,
                             Map<String, List<SerieDto>> seriesRegistradas,
                             Map<String, List<SerieDto>> anterior) { }

    public record SolicitudGuardarSeries(@NotNull LocalDate fecha, @NotNull String diaId,
                                  @NotNull String claveEjercicio, List<SerieDto> seriesRegistradas) { }

    public record SolicitudAlternarHecho(@NotNull LocalDate fecha, @NotNull String diaId) { }

    public record SolicitudMover(@NotNull LocalDate fecha, @NotNull String diaId) { }

    public record PuntoCargaDto(LocalDate fecha, double kgMaximo) { }

    public record SerieCargaDto(String claveEjercicio, String nombre, List<PuntoCargaDto> puntos) { }
}
