package com.vita.perfil;

import com.vita.seguridad.FiltroJwt;
import com.vita.perfil.datos.PerfilDto;
import com.vita.perfil.datos.SolicitudActualizarPerfil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** Capa MVC del dominio perfil. El usuario se identifica con la token JWT (FiltroJwt). */
@RestController
@RequestMapping("/api/v1/perfil")
public class ControladorPerfil {

    private final ServicioPerfil servicio;

    public ControladorPerfil(ServicioPerfil servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public PerfilDto get(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicio.get(codigo);
    }

    @PutMapping
    public PerfilDto update(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                             @Valid @RequestBody SolicitudActualizarPerfil request) {
        return servicio.update(codigo, request);
    }
}
