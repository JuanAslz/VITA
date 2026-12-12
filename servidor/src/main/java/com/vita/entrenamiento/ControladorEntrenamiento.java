package com.vita.entrenamiento;

import com.vita.seguridad.FiltroJwt;
import com.vita.entrenamiento.datos.EntrenamientoDatos.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/entrenamiento")
public class ControladorEntrenamiento {

    private final ServicioEntrenamiento servicio;

    public ControladorEntrenamiento(ServicioEntrenamiento servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/programa")
    public List<DiaDto> program() {
        return servicio.program();
    }

    @GetMapping("/sesion")
    public SesionDto sesion(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.sesion(codigo, fecha);
    }

    @PostMapping("/sesion/alternar-hecho")
    public SesionDto toggleDone(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                 @Valid @RequestBody SolicitudAlternarHecho request) {
        return servicio.toggleDone(codigo, request);
    }

    @PutMapping("/sesion/series")
    public SesionDto guardarSeries(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                               @Valid @RequestBody SolicitudGuardarSeries request) {
        return servicio.guardarSeries(codigo, request);
    }

    @PostMapping("/mover")
    public void move(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                     @Valid @RequestBody SolicitudMover request) {
        servicio.move(codigo, request);
    }

    @GetMapping("/cargas")
    public List<SerieCargaDto> loads(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicio.loads(codigo);
    }
}
