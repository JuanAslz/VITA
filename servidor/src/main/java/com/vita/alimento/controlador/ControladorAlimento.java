package com.vita.alimento.controlador;

import com.vita.alimento.datos.RespuestaAlimento;
import com.vita.alimento.datos.RespuestaCategoria;
import com.vita.alimento.datos.SolicitudAlimento;
import com.vita.alimento.modelo.Origen;
import com.vita.alimento.modelo.Pagina;
import com.vita.alimento.servicio.ServicioAlimento;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controlador delgado: recibe, delega al servicio y arma la respuesta HTTP.
 *  GET    /api/v1/alimentos          200 (+ X-Total-Count)
 *  GET    /api/v1/alimentos/{id}     200 / 404
 *  POST   /api/v1/alimentos          201 + Location / 400 / 409
 *  PUT    /api/v1/alimentos/{id}     200 / 400 / 404 / 409
 *  DELETE /api/v1/alimentos/{id}     204 / 404 / 409
 */
@RestController
@RequestMapping("/api/v1")
public class ControladorAlimento {

    private final ServicioAlimento servicio;

    public ControladorAlimento(ServicioAlimento servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/alimentos")
    public ResponseEntity<List<RespuestaAlimento>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        Pagina<RespuestaAlimento> resultado = servicio.listar(busqueda, categoriaId, pagina, tamano);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(resultado.total()))
                .body(resultado.contenido());
    }

    @GetMapping("/alimentos/{id}")
    public RespuestaAlimento obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/alimentos")
    public ResponseEntity<RespuestaAlimento> crear(@Valid @RequestBody SolicitudAlimento solicitud) {
        RespuestaAlimento creado = servicio.crear(solicitud, Origen.VITA);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/alimentos/{id}")
    public RespuestaAlimento actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudAlimento solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/alimentos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Tabla relacionada: alimenta el select del formulario y el filtro del listado. */
    @GetMapping("/categorias")
    public List<RespuestaCategoria> categorias() {
        return servicio.categorias();
    }
}
