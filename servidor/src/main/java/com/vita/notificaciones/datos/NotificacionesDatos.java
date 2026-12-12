package com.vita.notificaciones.datos;

import java.util.List;
import java.util.Map;

/** DTOs de notificaciones (estructura compartida con el frontend). */
public final class NotificacionesDatos {
    private NotificacionesDatos() { }

    public record SolicitudSuscripcion(String endpoint, Keys claves) {
        public record Keys(String p256dh, String auth) { }
    }

    public record CargaPush(String titulo, String cuerpo, String url, String etiqueta) { }

    // Configuración de avisos
    public record ConfiguracionNotificaciones(
            String silencioIni, String silencioFin,
            Agua agua, Comidas comidas, Entreno entreno, Progreso progreso) { }

    public record Agua(boolean activo, String modo, int cadaMin,
                       String franjaIni, String franjaFin, List<String> horas, boolean metaFrena) { }

    public record Comidas(boolean activo, Map<String, Boolean> porComida) { }

    public record Entreno(boolean activo, String hora, int anticipacionMin) { }

    public record Progreso(boolean activo, int dia, String hora) { }
}
