package com.vita.cita.datos;

import com.vita.cita.Cita;

import java.time.LocalDateTime;

/** DTO de salida: la entidad nunca sale directo por la API. Incluye el nombre del odontólogo. */
public record RespuestaCita(
        Long id,
        String codigo,
        String pacienteNombre,
        String cedula,
        LocalDateTime fechaHora,
        Integer duracionMin,
        String estado,
        Long odontologoId,
        String odontologoNombre) {

    public static RespuestaCita desde(Cita c) {
        return new RespuestaCita(c.getId(), c.getCodigo(), c.getPacienteNombre(), c.getCedula(), c.getFechaHora(),
                c.getDuracionMin(), c.getEstado().name(), c.getOdontologo().getId(), c.getOdontologo().getNombre());
    }
}
