package com.vita.progreso;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RepositorioProgreso extends JpaRepository<RegistroPeso, Long> {
    List<RegistroPeso> findByCodigoUsuarioOrderByFechaAsc(String codigoUsuario);
    Optional<RegistroPeso> findByCodigoUsuarioAndFecha(String codigoUsuario, LocalDate fecha);
}
