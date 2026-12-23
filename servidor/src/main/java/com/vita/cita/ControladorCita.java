package com.vita.cita;

import com.vita.cita.datos.RespuestaCita;
import com.vita.cita.datos.RespuestaOdontologo;
import com.vita.cita.datos.SolicitudCita;
import com.vita.seguridad.SoloAdministrador;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controlador delgado: recibe, delega al servicio y arma la respuesta HTTP.
 * Todas las rutas exigen token (401, FiltroJwt); eliminar exige además el rol ADMIN (403).
 */
@RestController
@RequestMapping("/api/v1")
public class ControladorCita {

    private final ServicioCita servicio;

    public ControladorCita(ServicioCita servicio) {
        this.servicio = servicio;
    }

    /** 200 */
    @GetMapping("/citas")
    public List<RespuestaCita> listar() {
        return servicio.listar();
    }

    /** 200 · 404 */
    @GetMapping("/citas/{id}")
    public RespuestaCita obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    /** 201 + Location · 400 · 409 */
    @PostMapping("/citas")
    public ResponseEntity<RespuestaCita> crear(@Valid @RequestBody SolicitudCita solicitud) {
        RespuestaCita creada = servicio.crear(solicitud);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    /** 200 · 400 · 404 · 409 */
    @PutMapping("/citas/{id}")
    public RespuestaCita actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudCita solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    /** 204 · 403 · 404 */
    @SoloAdministrador
    @DeleteMapping("/citas/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Tabla relacionada: llena el select del formulario. */
    @GetMapping("/odontologos")
    public List<RespuestaOdontologo> odontologos() {
        return servicio.odontologos();
    }
}
