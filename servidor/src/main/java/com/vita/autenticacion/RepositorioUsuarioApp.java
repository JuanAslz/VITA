package com.vita.autenticacion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositorioUsuarioApp extends JpaRepository<UsuarioApp, Long> {
    Optional<UsuarioApp> findByUsuario(String usuario);
    Optional<UsuarioApp> findByCedula(String cedula);
}
