package com.vita.cita;

import com.vita.cita.datos.RespuestaCita;
import com.vita.cita.datos.RespuestaOdontologo;
import com.vita.cita.datos.SolicitudCita;

import java.util.List;

/** Contrato del módulo de citas. Lo usan el controlador REST y el servicio SOAP. */
public interface ServicioCita {

    List<RespuestaCita> listar();

    RespuestaCita obtener(Long id);

    RespuestaCita obtenerPorCodigo(String codigo);

    RespuestaCita crear(SolicitudCita solicitud);

    RespuestaCita actualizar(Long id, SolicitudCita solicitud);

    void eliminar(Long id);

    List<RespuestaOdontologo> odontologos();
}
