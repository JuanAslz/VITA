package com.vita.progreso;

import org.springframework.http.HttpStatus;
import com.vita.seguridad.FiltroJwt;
import com.vita.progreso.datos.ProgresoDatos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/progreso")
public class ControladorProgreso {

    private final ServicioProgreso servicio;

    public ControladorProgreso(ServicioProgreso servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/resumen")
    public ResumenProgresoDto overview(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicio.overview(codigo);
    }

    @GetMapping("/pesos")
    public List<PesoDto> weights(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicio.weights(codigo);
    }

    @PostMapping("/pesos")
    public PesoDto addWeight(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                               @Valid @RequestBody SolicitudAgregarPeso request) {
        return servicio.addWeight(codigo, request);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/pesos/{id}")
    public void deleteWeight(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                             @PathVariable Long id) {
        servicio.deleteWeight(codigo, id);
    }
}
