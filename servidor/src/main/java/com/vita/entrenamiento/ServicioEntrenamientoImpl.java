package com.vita.entrenamiento;

import com.vita.entrenamiento.datos.EntrenamientoDatos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ServicioEntrenamientoImpl implements ServicioEntrenamiento {

    /** Metadatos de cada día: nombre, tipo, foco. */
    private static final Map<String, String[]> DAY_META = Map.of(
            "lunes", new String[]{"Pierna A", "fuerza", "Cuádriceps y femoral"},
            "martes", new String[]{"Torso A", "fuerza", "Empuje y tirón"},
            "miercoles", new String[]{"Cardio y abdomen", "cardio", "Capacidad aeróbica y core"},
            "jueves", new String[]{"Pierna B", "fuerza", "Cadena posterior y glúteo"},
            "viernes", new String[]{"Torso B", "fuerza", "Hombro y espalda"});

    private static final List<String> ORDEN_DIAS = List.of("lunes", "martes", "miercoles", "jueves", "viernes");

    private final RepositorioEjercicio repositorioEjercicio;
    private final RepositorioSesionEntreno sessionRepository;
    private final RepositorioPlanDia repositorioPlanDia;

    public ServicioEntrenamientoImpl(RepositorioEjercicio repositorioEjercicio,
                               RepositorioSesionEntreno sessionRepository,
                               RepositorioPlanDia repositorioPlanDia) {
        this.repositorioEjercicio = repositorioEjercicio;
        this.sessionRepository = sessionRepository;
        this.repositorioPlanDia = repositorioPlanDia;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiaDto> program() {
        List<DiaDto> days = new ArrayList<>();
        for (String diaId : ORDEN_DIAS) {
            days.add(buildDay(diaId));
        }
        return days;
    }

    private DiaDto buildDay(String diaId) {
        String[] meta = DAY_META.getOrDefault(diaId, new String[]{diaId, "fuerza", ""});
        List<EjercicioDto> ex = repositorioEjercicio.findByDiaIdOrderByOrden(diaId).stream()
                .map(e -> new EjercicioDto(e.getClaveEjercicio(), e.getNombre(), e.getGrupo(), e.getTecnica(),
                        e.getSeries(), e.getReps(), e.getDescanso(), e.getCasa(),
                        new ArrayList<>(e.getSustituciones())))
                .toList();
        return new DiaDto(diaId, meta[0], meta[1], meta[2], ex);
    }

    @Override
    @Transactional(readOnly = true)
    public String plannedDiaId(String codigoUsuario, LocalDate fecha) {
        return repositorioPlanDia.findByCodigoUsuarioAndFecha(codigoUsuario, fecha)
                .map(PlanDia::getDiaId)
                .orElseGet(() -> weekdayDiaId(fecha));
    }

    private String weekdayDiaId(LocalDate fecha) {
        DayOfWeek d = fecha.getDayOfWeek();
        return switch (d) {
            case MONDAY -> "lunes";
            case TUESDAY -> "martes";
            case WEDNESDAY -> "miercoles";
            case THURSDAY -> "jueves";
            case FRIDAY -> "viernes";
            default -> null;
        };
    }

    @Override
    @Transactional(readOnly = true)
    public SesionDto sesion(String codigoUsuario, LocalDate fecha) {
        String diaId = plannedDiaId(codigoUsuario, fecha);
        SesionEntreno s = sessionRepository.findByCodigoUsuarioAndFecha(codigoUsuario, fecha).orElse(null);
        Map<String, List<SerieDto>> seriesRegistradas = s != null ? groupSeriesRegistradas(s) : Map.of();
        String nombre = diaId != null && DAY_META.containsKey(diaId) ? DAY_META.get(diaId)[0] : null;

        Map<String, List<SerieDto>> anterior = new HashMap<>();
        if (diaId != null) {
            List<SesionEntreno> prev = sessionRepository
                    .findByCodigoUsuarioAndDiaIdAndFechaBeforeOrderByFechaDesc(codigoUsuario, diaId, fecha);
            for (Ejercicio e : repositorioEjercicio.findByDiaIdOrderByOrden(diaId)) {
                for (SesionEntreno ps : prev) {
                    List<SerieDto> prevSeriesRegistradas = groupSeriesRegistradas(ps).get(e.getClaveEjercicio());
                    if (prevSeriesRegistradas != null && !prevSeriesRegistradas.isEmpty()) { anterior.put(e.getClaveEjercicio(), prevSeriesRegistradas); break; }
                }
            }
        }
        return new SesionDto(fecha, diaId, nombre, s != null && s.isHecho(), seriesRegistradas, anterior);
    }

    private Map<String, List<SerieDto>> groupSeriesRegistradas(SesionEntreno s) {
        return s.getSeriesRegistradas().stream()
                .collect(Collectors.groupingBy(RegistroSerie::getClaveEjercicio,
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                                .sorted(Comparator.comparingInt(RegistroSerie::getSerie))
                                .map(x -> new SerieDto(x.getSerie(), x.getKg(), x.getReps()))
                                .toList())));
    }

    private SesionEntreno getOrCreate(String codigoUsuario, LocalDate fecha, String diaId) {
        return sessionRepository.findByCodigoUsuarioAndFecha(codigoUsuario, fecha).orElseGet(() ->
                sessionRepository.save(new SesionEntreno(codigoUsuario, fecha, diaId)));
    }

    @Override
    @Transactional
    public SesionDto toggleDone(String codigoUsuario, SolicitudAlternarHecho r) {
        SesionEntreno s = getOrCreate(codigoUsuario, r.fecha(), r.diaId());
        if (s.getDiaId() == null) s.setDiaId(r.diaId());
        s.setHecho(!s.isHecho());
        sessionRepository.save(s);
        return sesion(codigoUsuario, r.fecha());
    }

    @Override
    @Transactional
    public SesionDto guardarSeries(String codigoUsuario, SolicitudGuardarSeries r) {
        SesionEntreno s = getOrCreate(codigoUsuario, r.fecha(), r.diaId());
        if (s.getDiaId() == null) s.setDiaId(r.diaId());
        s.getSeriesRegistradas().removeIf(x -> x.getClaveEjercicio().equals(r.claveEjercicio()));
        if (r.seriesRegistradas() != null) {
            int i = 1;
            for (SerieDto set : r.seriesRegistradas()) {
                s.getSeriesRegistradas().add(new RegistroSerie(s, r.claveEjercicio(), i++, set.kg(), set.reps()));
            }
        }
        sessionRepository.save(s);
        return sesion(codigoUsuario, r.fecha());
    }

    @Override
    @Transactional
    public void move(String codigoUsuario, SolicitudMover r) {
        PlanDia plan = repositorioPlanDia.findByCodigoUsuarioAndFecha(codigoUsuario, r.fecha())
                .orElseGet(() -> new PlanDia(codigoUsuario, r.fecha(), r.diaId()));
        plan.setDiaId(r.diaId());
        repositorioPlanDia.save(plan);
        sessionRepository.findByCodigoUsuarioAndFecha(codigoUsuario, r.fecha()).ifPresent(s -> {
            s.setDiaId(r.diaId());
            sessionRepository.save(s);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<SerieCargaDto> loads(String codigoUsuario) {
        Map<String, String> nombres = repositorioEjercicio.findAll().stream()
                .collect(Collectors.toMap(Ejercicio::getClaveEjercicio, Ejercicio::getNombre, (a, b) -> a));
        Map<String, List<PuntoCargaDto>> byEx = new LinkedHashMap<>();
        for (SesionEntreno s : sessionRepository.findByCodigoUsuarioOrderByFechaAsc(codigoUsuario)) {
            Map<String, List<SerieDto>> grouped = groupSeriesRegistradas(s);
            for (var entry : grouped.entrySet()) {
                double max = entry.getValue().stream()
                        .map(SerieDto::kg).filter(Objects::nonNull).mapToDouble(Double::doubleValue).max().orElse(0);
                if (max > 0) byEx.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                        .add(new PuntoCargaDto(s.getFecha(), max));
            }
        }
        return byEx.entrySet().stream()
                .map(e -> new SerieCargaDto(e.getKey(), nombres.getOrDefault(e.getKey(), e.getKey()), e.getValue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long completedSessions(String codigoUsuario, LocalDate from, LocalDate to) {
        return sessionRepository.countByCodigoUsuarioAndHechoIsTrueAndFechaBetween(codigoUsuario, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean doneActivo(String codigoUsuario, LocalDate fecha) {
        return sessionRepository.findByCodigoUsuarioAndFecha(codigoUsuario, fecha).map(SesionEntreno::isHecho).orElse(false);
    }
}
