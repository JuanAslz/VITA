package com.vita.entrenamiento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

interface RepositorioEjercicio extends JpaRepository<Ejercicio, Long> {
    List<Ejercicio> findByDiaIdOrderByOrden(String diaId);
    List<Ejercicio> findAllByOrderByOrdenAsc();
}

interface RepositorioSesionEntreno extends JpaRepository<SesionEntreno, Long> {
    Optional<SesionEntreno> findByCodigoUsuarioAndFecha(String codigoUsuario, LocalDate fecha);
    List<SesionEntreno> findByCodigoUsuarioAndHechoIsTrue(String codigoUsuario);
    List<SesionEntreno> findByCodigoUsuarioAndDiaIdAndFechaBeforeOrderByFechaDesc(String codigoUsuario, String diaId, LocalDate fecha);
    List<SesionEntreno> findByCodigoUsuarioOrderByFechaAsc(String codigoUsuario);
    long countByCodigoUsuarioAndHechoIsTrueAndFechaBetween(String codigoUsuario, LocalDate from, LocalDate to);
}

interface RepositorioPlanDia extends JpaRepository<PlanDia, Long> {
    Optional<PlanDia> findByCodigoUsuarioAndFecha(String codigoUsuario, LocalDate fecha);
}
