package com.vita.autenticacion;

import com.vita.autenticacion.datos.AutenticacionDatos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/autenticacion")
public class ControladorAutenticacion {

    private final ServicioAutenticacion servicio;

    public ControladorAutenticacion(ServicioAutenticacion servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/iniciar-sesion")
    public RespuestaLogin login(@Valid @RequestBody SolicitudLogin request) {
        return servicio.login(request);
    }

    @PostMapping("/registrar")
    public RespuestaLogin register(@Valid @RequestBody SolicitudRegistro request) {
        return servicio.register(request);
    }
}
