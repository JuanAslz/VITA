package com.vita.cita.datos;

import com.vita.cita.Odontologo;

import java.math.BigDecimal;

/** Opción del select de odontólogos. */
public record RespuestaOdontologo(Long id, String nombre, BigDecimal valorConsulta) {

    public static RespuestaOdontologo desde(Odontologo o) {
        return new RespuestaOdontologo(o.getId(), o.getNombre(), o.getValorConsulta());
    }
}
