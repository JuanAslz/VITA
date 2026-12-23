package com.vita.cita;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de las citas. Spring Data genera el SQL a partir del nombre de cada método.
 * EntityGraph trae el odontólogo en la misma consulta (JOIN) y evita una consulta extra por fila.
 */
public interface RepositorioCita extends JpaRepository<Cita, Long> {

    @EntityGraph(attributePaths = "odontologo")
    List<Cita> findAllByOrderByFechaHoraAsc();

    @EntityGraph(attributePaths = "odontologo")
    Optional<Cita> findByCodigo(String codigo);

    /** Citas de un odontólogo en una fecha y hora exactas con cierto estado (para la regla de negocio). */
    List<Cita> findByOdontologoIdAndFechaHoraAndEstado(Long odontologoId, LocalDateTime fechaHora, EstadoCita estado);
}
