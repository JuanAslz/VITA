package com.vita.autenticacion;

import com.vita.autenticacion.datos.AutenticacionDatos.*;

/** Contrato de autenticación (SOLID: el controlador depende de esta abstracción). */
public interface ServicioAutenticacion {
    RespuestaLogin login(SolicitudLogin request);
    RespuestaLogin register(SolicitudRegistro request);
}
