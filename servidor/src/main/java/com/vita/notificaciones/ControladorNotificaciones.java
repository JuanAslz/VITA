package com.vita.notificaciones;

import com.vita.seguridad.FiltroJwt;
import com.vita.notificaciones.datos.NotificacionesDatos.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class ControladorNotificaciones {

    private final ServicioNotificaciones servicio;

    public ControladorNotificaciones(ServicioNotificaciones servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/clave-publica-vapid")
    public Map<String, Object> vapidKey() {
        return Map.of("key", servicio.publicKey(), "configured", servicio.pushConfigured());
    }

    @PostMapping("/suscribir")
    public Map<String, Object> subscribe(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                         @RequestBody SolicitudSuscripcion request) {
        servicio.subscribe(codigo, request);
        return Map.of("ok", true);
    }

    @GetMapping("/configuracion")
    public ConfiguracionNotificaciones getConfiguracion(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicio.getConfiguracion(codigo);
    }

    @PutMapping("/configuracion")
    public Map<String, Object> saveConfiguracion(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                          @RequestBody ConfiguracionNotificaciones configuracion) {
        servicio.saveConfiguracion(codigo, configuracion);
        return Map.of("ok", true);
    }

    @PostMapping("/prueba")
    public Map<String, Object> test(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        int sent = servicio.test(codigo);
        return Map.of("ok", true, "enviadas", sent);
    }
}
