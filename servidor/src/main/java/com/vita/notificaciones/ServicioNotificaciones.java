package com.vita.notificaciones;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vita.notificaciones.datos.NotificacionesDatos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Orquesta suscripciones, configuración y envío de notificaciones a un usuario. */
@Service
public class ServicioNotificaciones {

    private final RepositorioSuscripcionPush subscriptionRepository;
    private final RepositorioConfiguracionNotificacion configRepository;
    private final ServicioWebPush servicioWebPush;
    private final ObjectMapper mapeador;

    public ServicioNotificaciones(RepositorioSuscripcionPush subscriptionRepository,
                               RepositorioConfiguracionNotificacion configRepository,
                               ServicioWebPush servicioWebPush, ObjectMapper mapeador) {
        this.subscriptionRepository = subscriptionRepository;
        this.configRepository = configRepository;
        this.servicioWebPush = servicioWebPush;
        this.mapeador = mapeador;
    }

    public boolean pushConfigured() { return servicioWebPush.isConfigured(); }
    public String publicKey() { return servicioWebPush.publicKey(); }

    @Transactional
    public void subscribe(String codigoUsuario, SolicitudSuscripcion req) {
        if (req.endpoint() == null || req.claves() == null) {
            throw new IllegalArgumentException("Suscripción incompleta");
        }
        SuscripcionPush sub = subscriptionRepository.findByEndpoint(req.endpoint())
                .orElseGet(() -> new SuscripcionPush(codigoUsuario, req.endpoint(),
                        req.claves().p256dh(), req.claves().auth()));
        subscriptionRepository.save(sub);
    }

    @Transactional
    public void saveConfiguracion(String codigoUsuario, ConfiguracionNotificaciones configuracion) {
        try {
            String json = mapeador.writeValueAsString(configuracion);
            ConfiguracionNotificacionEntidad e = configRepository.findByCodigoUsuario(codigoUsuario)
                    .orElseGet(() -> new ConfiguracionNotificacionEntidad(codigoUsuario, json));
            e.setConfiguracion(json);
            configRepository.save(e);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Configuración no válida");
        }
    }

    @Transactional(readOnly = true)
    public ConfiguracionNotificaciones getConfiguracion(String codigoUsuario) {
        return configRepository.findByCodigoUsuario(codigoUsuario)
                .map(e -> parse(e.getConfiguracion()))
                .orElse(null);
    }

    public ConfiguracionNotificaciones parse(String json) {
        try { return mapeador.readValue(json, ConfiguracionNotificaciones.class); }
        catch (Exception e) { return null; }
    }

    @Transactional
    public int sendToUser(String codigoUsuario, CargaPush payload) {
        List<SuscripcionPush> subs = subscriptionRepository.findByCodigoUsuario(codigoUsuario);
        int sent = 0;
        for (SuscripcionPush s : subs) {
            boolean alive = servicioWebPush.send(s, payload);
            if (!alive) subscriptionRepository.delete(s);
            else sent++;
        }
        return sent;
    }

    @Transactional
    public int test(String codigoUsuario) {
        if (!servicioWebPush.isConfigured()) throw new IllegalStateException("Push no configurado (VAPID)");
        return sendToUser(codigoUsuario, new CargaPush(
                "VITA — prueba ✅",
                "Si ves esto, las notificaciones funcionan aunque la app esté cerrada.",
                "/", "test"));
    }
}
