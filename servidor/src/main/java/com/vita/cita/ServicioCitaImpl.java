package com.vita.cita;

import com.vita.cita.datos.RespuestaCita;
import com.vita.cita.datos.RespuestaOdontologo;
import com.vita.cita.datos.SolicitudCita;
import com.vita.comun.ExcepcionConflicto;
import com.vita.comun.ExcepcionNoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Lógica del módulo de citas. Aquí vive la regla de negocio, no en el controlador ni en el front. */
@Service
@Transactional(readOnly = true)
public class ServicioCitaImpl implements ServicioCita {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    private final RepositorioCita citas;
    private final RepositorioOdontologo odontologos;

    public ServicioCitaImpl(RepositorioCita citas, RepositorioOdontologo odontologos) {
        this.citas = citas;
        this.odontologos = odontologos;
    }

    @Override
    public List<RespuestaCita> listar() {
        return citas.findAllByOrderByFechaHoraAsc().stream().map(RespuestaCita::desde).toList();
    }

    @Override
    public RespuestaCita obtener(Long id) {
        return RespuestaCita.desde(buscar(id));
    }

    @Override
    public RespuestaCita obtenerPorCodigo(String codigo) {
        return citas.findByCodigo(codigo)
                .map(RespuestaCita::desde)
                .orElseThrow(() -> new ExcepcionNoEncontrado("No existe una cita con el código " + codigo));
    }

    @Override
    @Transactional
    public RespuestaCita crear(SolicitudCita solicitud) {
        return guardar(new Cita(), solicitud);
    }

    @Override
    @Transactional
    public RespuestaCita actualizar(Long id, SolicitudCita solicitud) {
        return guardar(buscar(id), solicitud);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        citas.delete(buscar(id));
    }

    @Override
    public List<RespuestaOdontologo> odontologos() {
        return odontologos.findAllByOrderByNombreAsc().stream().map(RespuestaOdontologo::desde).toList();
    }

    private Cita buscar(Long id) {
        return citas.findById(id).orElseThrow(() -> new ExcepcionNoEncontrado("No existe la cita " + id));
    }

    /** Crear y editar comparten los mismos pasos: verificar las reglas, copiar los datos y guardar. */
    private RespuestaCita guardar(Cita cita, SolicitudCita s) {
        Odontologo odontologo = odontologos.findById(s.odontologoId())
                .orElseThrow(() -> new ExcepcionConflicto("odontologoId", "El odontólogo no existe"));
        // La agenda trabaja en minutos: 10:00:30 cuenta como 10:00.
        LocalDateTime fechaHora = s.fechaHora().truncatedTo(ChronoUnit.MINUTES);
        EstadoCita estado = EstadoCita.valueOf(s.estado());

        // Va antes de modificar la cita: si no, Hibernate enviaría el UPDATE antes de consultar.
        verificarAgenda(cita.getId(), odontologo, fechaHora, estado);

        cita.setCodigo(s.codigo());
        cita.setPacienteNombre(s.pacienteNombre().trim());
        cita.setCedula(s.cedula());
        cita.setFechaHora(fechaHora);
        cita.setDuracionMin(s.duracionMin());
        cita.setEstado(estado);
        cita.setOdontologo(odontologo);
        // saveAndFlush envía el SQL ya mismo; un código repetido lo rechaza la UNIQUE y sale como 409.
        return RespuestaCita.desde(citas.saveAndFlush(cita));
    }

    /**
     * REGLA DE NEGOCIO: un odontólogo no puede tener dos citas AGENDADAS en la misma fecha y hora.
     * Al editar se ignora la propia cita (idActual) para que no choque consigo misma.
     */
    private void verificarAgenda(Long idActual, Odontologo odontologo, LocalDateTime fechaHora, EstadoCita estado) {
        if (estado != EstadoCita.AGENDADA) return;
        boolean ocupado = citas
                .findByOdontologoIdAndFechaHoraAndEstado(odontologo.getId(), fechaHora, EstadoCita.AGENDADA).stream()
                .anyMatch(otra -> !otra.getId().equals(idActual));
        if (ocupado) {
            throw new ExcepcionConflicto("fechaHora",
                    odontologo.getNombre() + " ya tiene una cita agendada el " + fechaHora.format(FORMATO));
        }
    }
}
