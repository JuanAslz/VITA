package com.vita.notificaciones;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vita.notificaciones.datos.NotificacionesDatos.CargaPush;
import jakarta.annotation.PostConstruct;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Subscription;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Security;

/** Encapsula el envío Web Push (VAPID). Única responsabilidad: enviar una notificación. */
@Service
public class ServicioWebPush {

    private static final Logger log = LoggerFactory.getLogger(ServicioWebPush.class);

    private final String publicKey;
    private final String privateKey;
    private final String subject;
    private final ObjectMapper mapeador;
    private PushService pushService;

    public ServicioWebPush(@Value("${vita.push.public-key}") String publicKey,
                          @Value("${vita.push.private-key}") String privateKey,
                          @Value("${vita.push.subject}") String subject,
                          ObjectMapper mapeador) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.subject = subject;
        this.mapeador = mapeador;
    }

    @PostConstruct
    void init() {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        if (isConfigured()) {
            try {
                pushService = new PushService(publicKey, privateKey, subject);
                log.info("[VITA] Web Push configurado.");
            } catch (Exception e) {
                log.warn("[VITA] No se pudo iniciar Web Push: {}", e.getMessage());
            }
        } else {
            log.warn("[VITA] Faltan claves VAPID (vita.push.*). El push está desactivado. " +
                    "Genera claves con:  npx web-push generate-vapid-claves");
        }
    }

    public boolean isConfigured() {
        return publicKey != null && !publicKey.isBlank() && privateKey != null && !privateKey.isBlank();
    }

    public String publicKey() {
        return isConfigured() ? publicKey : null;
    }

    /** Envía la notificación. Devuelve false solo si la suscripción está claramente caducada. */
    public boolean send(SuscripcionPush sub, CargaPush payload) {
        if (pushService == null) throw new IllegalStateException("Web Push no configurado");
        try {
            Subscription subscription = new Subscription(sub.getEndpoint(),
                    new Subscription.Keys(sub.getP256dh(), sub.getAuth()));
            String json = mapeador.writeValueAsString(payload);
            Object response = pushService.send(new Notification(subscription, json));
            Integer codigo = statusCode(response);
            if (codigo != null && (codigo == 404 || codigo == 410)) return false; // caducada
            return true;
        } catch (Exception e) {
            log.warn("[VITA] Error enviando push: {}", e.getMessage());
            return true; // no la borramos por un error transitorio
        }
    }

    /** Lee el código de estado sin acoplarse a la versión del cliente HTTP (httpclient 4 o 5). */
    private Integer statusCode(Object response) {
        if (response == null) return null;
        try {
            try {
                var m = response.getClass().getMethod("getCode"); // httpclient 5
                return (Integer) m.invoke(response);
            } catch (NoSuchMethodException ignored) {
                var sl = response.getClass().getMethod("getStatusLine").invoke(response); // httpclient 4
                return (Integer) sl.getClass().getMethod("getStatusCode").invoke(sl);
            }
        } catch (Exception e) {
            return null;
        }
    }
}
