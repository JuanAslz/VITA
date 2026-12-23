package com.vita.cita.datos;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * DTO de entrada para crear o editar una cita.
 * Cada mensaje sale tal cual debajo de su campo en el formulario (respuesta 400).
 */
public record SolicitudCita(

        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^CIT-\\d{4}$", message = "Usa el formato CIT-0001")
        String codigo,

        @NotBlank(message = "El nombre del paciente es obligatorio")
        @Size(min = 3, max = 80, message = "Entre 3 y 80 caracteres")
        String pacienteNombre,

        @NotBlank(message = "La cédula es obligatoria")
        @Pattern(regexp = "^\\d{10}$", message = "La cédula debe tener 10 dígitos")
        String cedula,

        @NotNull(message = "La fecha y hora son obligatorias")
        LocalDateTime fechaHora,

        @NotNull(message = "La duración es obligatoria")
        @Min(value = 15, message = "Mínimo 15 minutos")
        @Max(value = 120, message = "Máximo 120 minutos")
        Integer duracionMin,

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "^(AGENDADA|ATENDIDA|CANCELADA)$", message = "Debe ser AGENDADA, ATENDIDA o CANCELADA")
        String estado,

        @NotNull(message = "Elige un odontólogo")
        @Positive(message = "Elige un odontólogo")
        Long odontologoId) { }
