package com.vita.agua;

import org.springframework.http.HttpStatus;
import com.vita.seguridad.FiltroJwt;
import com.vita.agua.datos.AguaDatos.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/agua")
public class ControladorAgua {

    private final ServicioAgua servicio;

    public ControladorAgua(ServicioAgua servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public AguaDiaDto dia(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.getDay(codigo, fecha);
    }

    @PostMapping
    public AguaDiaDto add(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                           @Valid @RequestBody SolicitudAgregarAgua request) {
        return servicio.add(codigo, request);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                       @PathVariable Long id) {
        servicio.delete(codigo, id);
    }
}
