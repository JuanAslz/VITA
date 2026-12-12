package com.vita.nutricion;

import com.vita.comun.ExcepcionNoEncontrado;
import com.vita.nutricion.datos.ComidaDatos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioComidasImpl implements ServicioComidas {

    private static final List<EntradaRanura> DEFAULT_SLOTS = List.of(
            new EntradaRanura("c1", "Desayuno", "07:00", 0),
            new EntradaRanura("c2", "Media mañana", "10:00", 1),
            new EntradaRanura("c3", "Almuerzo", "13:00", 2),
            new EntradaRanura("c4", "Media tarde", "16:30", 3),
            new EntradaRanura("c5", "Cena", "20:00", 4));

    private final RepositorioRanuraComida slotRepository;
    private final RepositorioRegistroComida logRepository;
    private final GuardadorComidaJdbc guardador;

    public ServicioComidasImpl(RepositorioRanuraComida slotRepository, RepositorioRegistroComida logRepository,
                               GuardadorComidaJdbc guardador) {
        this.slotRepository = slotRepository;
        this.logRepository = logRepository;
        this.guardador = guardador;
    }

    @Override
    @Transactional
    public List<RanuraComidaDto> getSlots(String codigoUsuario) {
        List<RanuraComida> ranuras = slotRepository.findByCodigoUsuarioOrderByOrden(codigoUsuario);
        if (ranuras.isEmpty()) {
            for (EntradaRanura s : DEFAULT_SLOTS) {
                slotRepository.save(new RanuraComida(codigoUsuario, s.claveRanura(), s.nombre(), s.hora(), s.orden()));
            }
            ranuras = slotRepository.findByCodigoUsuarioOrderByOrden(codigoUsuario);
        }
        return ranuras.stream().map(this::toSlotDto).toList();
    }

    @Override
    @Transactional
    public List<RanuraComidaDto> updateSlots(String codigoUsuario, SolicitudActualizarRanuras request) {
        List<RanuraComida> existing = slotRepository.findByCodigoUsuarioOrderByOrden(codigoUsuario);
        for (EntradaRanura in : request.ranuras()) {
            existing.stream().filter(s -> s.getClaveRanura().equals(in.claveRanura())).findFirst()
                    .ifPresentOrElse(s -> {
                        s.setNombre(in.nombre());
                        s.setHora(in.hora());
                        s.setOrden(in.orden());
                        slotRepository.save(s);
                    }, () -> slotRepository.save(
                            new RanuraComida(codigoUsuario, in.claveRanura(), in.nombre(), in.hora(), in.orden())));
        }
        return getSlots(codigoUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroComidaDto> getLogs(String codigoUsuario, LocalDate fecha) {
        return logRepository.findByCodigoUsuarioAndFechaOrderByIdAsc(codigoUsuario, fecha)
                .stream().map(this::toLogDto).toList();
    }

    /** Cabecera + detalle en una transacción JDBC explícita (commit / rollback) en GuardadorComidaJdbc. */
    @Override
    public RegistroComidaDto add(String codigoUsuario, SolicitudCrearComida r) {
        long id = guardador.guardar(codigoUsuario, r);
        List<ItemDto> items = r.items() == null ? List.of() : r.items();
        return new RegistroComidaDto(id, r.fecha(), r.claveRanura(), r.nombre().trim(),
                r.kcal() != null ? r.kcal() : 0,
                r.proteina() != null ? r.proteina() : 0,
                r.carbohidratos() != null ? r.carbohidratos() : 0,
                r.grasa() != null ? r.grasa() : 0,
                r.estimado(), r.hora(), items);
    }

    @Override
    @Transactional
    public void delete(String codigoUsuario, Long id) {
        RegistroComida log = logRepository.findById(id)
                .filter(l -> l.getCodigoUsuario().equals(codigoUsuario))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Comida no encontrada"));
        logRepository.delete(log);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenNutricionDto summary(String codigoUsuario, LocalDate fecha) {
        List<RegistroComida> logs = logRepository.findByCodigoUsuarioAndFechaOrderByIdAsc(codigoUsuario, fecha);
        int kcal = logs.stream().mapToInt(RegistroComida::getKcal).sum();
        double proteina = round(logs.stream().mapToDouble(RegistroComida::getProteina).sum());
        double carbohidratos = round(logs.stream().mapToDouble(RegistroComida::getCarbohidratos).sum());
        double grasa = round(logs.stream().mapToDouble(RegistroComida::getGrasa).sum());
        return new ResumenNutricionDto(fecha, kcal, proteina, carbohidratos, grasa, logs.size());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRegistrada(String codigoUsuario, LocalDate fecha, String claveRanura) {
        return logRepository.findByCodigoUsuarioAndFechaOrderByIdAsc(codigoUsuario, fecha)
                .stream().anyMatch(l -> claveRanura.equals(l.getClaveRanura()));
    }

    private double round(double v) { return Math.round(v * 10) / 10.0; }

    private RanuraComidaDto toSlotDto(RanuraComida s) {
        return new RanuraComidaDto(s.getId(), s.getClaveRanura(), s.getNombre(), s.getHora(), s.getOrden());
    }

    private RegistroComidaDto toLogDto(RegistroComida l) {
        List<ItemDto> items = l.getItems().stream().map(i -> new ItemDto(i.getNombre(), i.getGramos())).toList();
        return new RegistroComidaDto(l.getId(), l.getFecha(), l.getClaveRanura(), l.getNombre(),
                l.getKcal(), l.getProteina(), l.getCarbohidratos(), l.getGrasa(), l.isEstimado(), l.getHora(), items);
    }
}
