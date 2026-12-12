package com.vita.perfil;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositorioPerfil extends JpaRepository<Perfil, Long> {
    Optional<Perfil> findByCodigoUsuario(String codigoUsuario);
}
