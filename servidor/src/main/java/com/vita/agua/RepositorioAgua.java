package com.vita.agua;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RepositorioAgua extends JpaRepository<RegistroAgua, Long> {
    List<RegistroAgua> findByCodigoUsuarioAndFechaOrderByIdAsc(String codigoUsuario, LocalDate fecha);
}
