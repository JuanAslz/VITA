package com.vita.notificaciones;

import com.vita.notificaciones.datos.NotificacionesDatos.*;
import com.vita.nutricion.ServicioComidas;
import com.vita.nutricion.datos.ComidaDatos.RanuraComidaDto;
import com.vita.perfil.Perfil;
import com.vita.perfil.ServicioPerfil;
import com.vita.entrenamiento.ServicioEntrenamiento;
import com.vita.agua.ServicioAgua;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * Revisa cada minuto qué avisos tocan y los envía, respetando las horas de
 * silencio y omitiendo lo ya registrado. Zona horaria: America/Guayaquil.
 */
@Component
public class ProgramadorNotificaciones {

    private static final Logger log = LoggerFactory.getLogger(ProgramadorNotificaciones.class);
    private static final ZoneId ZONE = ZoneId.of("America/Guayaquil");

    private final RepositorioConfiguracionNotificacion configRepository;
    private final ServicioNotificaciones servicioNotificaciones;
    private final ServicioComidas servicioComidas;
    private final ServicioAgua servicioAgua;
    private final ServicioEntrenamiento servicioEntrenamiento;
    private final ServicioPerfil servicioPerfil;

    private final Set<String> sent = Collections.synchronizedSet(new HashSet<>());
    private LocalDate sentDay;

    public ProgramadorNotificaciones(RepositorioConfiguracionNotificacion configRepository,
                                 ServicioNotificaciones servicioNotificaciones,
                                 ServicioComidas servicioComidas, ServicioAgua servicioAgua,
                                 ServicioEntrenamiento servicioEntrenamiento, ServicioPerfil servicioPerfil) {
        this.configRepository = configRepository;
        this.servicioNotificaciones = servicioNotificaciones;
        this.servicioComidas = servicioComidas;
        this.servicioAgua = servicioAgua;
        this.servicioEntrenamiento = servicioEntrenamiento;
        this.servicioPerfil = servicioPerfil;
    }

    @Scheduled(cron = "0 * * * * *", zone = "America/Guayaquil")
    public void tick() {
        if (!servicioNotificaciones.pushConfigured()) return;
        ZonedDateTime now = ZonedDateTime.now(ZONE);
        LocalDate fecha = now.toLocalDate();
        if (!fecha.equals(sentDay)) { sent.clear(); sentDay = fecha; }
        int minutes = now.getHour() * 60 + now.getMinute();
        String hm = String.format("%02d:%02d", now.getHour(), now.getMinute());
        int dow = now.getDayOfWeek().getValue() % 7; // domingo=0

        for (ConfiguracionNotificacionEntidad e : configRepository.findAll()) {
            try {
                ConfiguracionNotificaciones cfg = servicioNotificaciones.parse(e.getConfiguracion());
                if (cfg == null) continue;
                evaluar(e.getCodigoUsuario(), cfg, fecha, minutes, hm, dow);
            } catch (Exception ex) {
                log.warn("[VITA] Error evaluando avisos de {}: {}", e.getCodigoUsuario(), ex.getMessage());
            }
        }
    }

    private void evaluar(String codigo, ConfiguracionNotificaciones cfg, LocalDate fecha, int minutes, String hm, int dow) {
        if (enSilencio(cfg, minutes)) return;

        // AGUA
        if (cfg.agua() != null && cfg.agua().activo()) {
            Perfil p = servicioPerfil.getOrCreateEntity(codigo);
            int aguaHoy = servicioAgua.totalActivo(codigo, fecha);
            boolean metaAlcanzada = cfg.agua().metaFrena() && p.getMetaAguaMl() != null && aguaHoy >= p.getMetaAguaMl();
            if (!metaAlcanzada && horasAgua(cfg.agua()).contains(hm)) {
                enviarUnaVez(codigo, fecha, "agua-" + hm, new CargaPush(
                        "💧 Hora de tomar agua", "Llevas " + aguaHoy + " ml hoy. Toca para registrar.",
                        "/?action=agua", "agua"));
            }
        }

        // COMIDAS
        if (cfg.comidas() != null && cfg.comidas().activo() && cfg.comidas().porComida() != null) {
            for (RanuraComidaDto slot : servicioComidas.getSlots(codigo)) {
                if (!Boolean.TRUE.equals(cfg.comidas().porComida().get(slot.claveRanura()))) continue;
                if (!hm.equals(slot.hora())) continue;
                if (servicioComidas.isRegistrada(codigo, fecha, slot.claveRanura())) continue;
                enviarUnaVez(codigo, fecha, "comida-" + slot.claveRanura(), new CargaPush(
                        "🍽️ " + slot.nombre(), "Registra lo que comiste para seguir tu día.",
                        "/?tab=nutricion", "comida-" + slot.claveRanura()));
            }
        }

        // ENTRENAMIENTO
        if (cfg.entreno() != null && cfg.entreno().activo()) {
            String hora = cfg.entreno().hora() != null ? cfg.entreno().hora() : "18:30";
            int aviso = toMin(hora) - cfg.entreno().anticipacionMin();
            if (minutes == aviso && servicioEntrenamiento.plannedDiaId(codigo, fecha) != null
                    && !servicioEntrenamiento.doneActivo(codigo, fecha)) {
                enviarUnaVez(codigo, fecha, "entreno", new CargaPush(
                        "🏋️ Tu entreno se acerca", "A las " + hora + ". Revisa la rutina y prepara tu bolso.",
                        "/?tab=entreno", "entreno"));
            }
        }

        // PROGRESO (semanal)
        if (cfg.progreso() != null && cfg.progreso().activo()
                && dow == cfg.progreso().dia() && hm.equals(cfg.progreso().hora())) {
            enviarUnaVez(codigo, fecha, "progreso", new CargaPush(
                    "📈 Revisa tu semana", "Registra tu peso y mira cómo te fue.",
                    "/?tab=progreso&action=peso", "progreso"));
        }
    }

    private List<String> horasAgua(Agua agua) {
        if ("fijo".equals(agua.modo())) return agua.horas() != null ? agua.horas() : List.of();
        List<String> horas = new ArrayList<>();
        int ini = toMin(agua.franjaIni()), fin = toMin(agua.franjaFin());
        int cada = Math.max(15, agua.cadaMin());
        for (int t = ini; t <= fin; t += cada) horas.add(String.format("%02d:%02d", t / 60, t % 60));
        return horas;
    }

    private void enviarUnaVez(String codigo, LocalDate fecha, String key, CargaPush payload) {
        String full = codigo + "|" + fecha + "|" + key;
        if (sent.contains(full)) return;
        servicioNotificaciones.sendToUser(codigo, payload);
        sent.add(full);
    }

    private boolean enSilencio(ConfiguracionNotificaciones cfg, int minutes) {
        Integer a = cfg.silencioIni() != null ? toMin(cfg.silencioIni()) : null;
        Integer b = cfg.silencioFin() != null ? toMin(cfg.silencioFin()) : null;
        if (a == null || b == null) return false;
        return a <= b ? (minutes >= a && minutes < b) : (minutes >= a || minutes < b);
    }

    private int toMin(String hm) {
        if (hm == null || !hm.contains(":")) return 0;
        String[] p = hm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }
}
