package com.vita.foto;

import com.vita.foto.datos.FotoDatos.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/foto")
public class ControladorFoto {

    private final ServicioAnalisisFoto servicio;

    public ControladorFoto(ServicioAnalisisFoto servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/estado")
    public Map<String, Object> status() {
        return Map.of("configurado", servicio.isConfigured(), "proveedor", servicio.proveedor());
    }

    /** La foto se analiza y se descarta; no se almacena. */
    @PostMapping("/analizar")
    public RespuestaAnalisis analyze(@RequestBody SolicitudAnalizar request) {
        return servicio.analyze(request);
    }
}
