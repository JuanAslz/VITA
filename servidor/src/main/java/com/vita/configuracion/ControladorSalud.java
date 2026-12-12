package com.vita.configuracion;

import com.vita.notificaciones.ServicioNotificaciones;
import com.vita.foto.ServicioAnalisisFoto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ControladorSalud {

    private final ServicioNotificaciones servicioNotificaciones;
    private final ServicioAnalisisFoto servicioAnalisisFoto;

    public ControladorSalud(ServicioNotificaciones servicioNotificaciones, ServicioAnalisisFoto servicioAnalisisFoto) {
        this.servicioNotificaciones = servicioNotificaciones;
        this.servicioAnalisisFoto = servicioAnalisisFoto;
    }

    @GetMapping("/salud")
    public Map<String, Object> health() {
        return Map.of(
                "ok", true,
                "push", servicioNotificaciones.pushConfigured(),
                "ai", servicioAnalisisFoto.isConfigured());
    }
}
