package com.vita.cita;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepositorioOdontologo extends JpaRepository<Odontologo, Long> {

    List<Odontologo> findAllByOrderByNombreAsc();
}
