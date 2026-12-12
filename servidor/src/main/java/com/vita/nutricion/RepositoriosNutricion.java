package com.vita.nutricion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/** Repositorios JPA del dominio nutrición (agrupados por cercanía; cada uno es una abstracción independiente). */
interface RepositorioReceta extends JpaRepository<Receta, Long> { }

interface RepositorioRanuraComida extends JpaRepository<RanuraComida, Long> {
    List<RanuraComida> findByCodigoUsuarioOrderByOrden(String codigoUsuario);
}

interface RepositorioRegistroComida extends JpaRepository<RegistroComida, Long> {
    List<RegistroComida> findByCodigoUsuarioAndFechaOrderByIdAsc(String codigoUsuario, LocalDate fecha);
}
