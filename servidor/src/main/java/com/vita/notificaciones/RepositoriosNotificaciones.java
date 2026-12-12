package com.vita.notificaciones;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface RepositorioSuscripcionPush extends JpaRepository<SuscripcionPush, Long> {
    List<SuscripcionPush> findByCodigoUsuario(String codigoUsuario);
    Optional<SuscripcionPush> findByEndpoint(String endpoint);
}

interface RepositorioConfiguracionNotificacion extends JpaRepository<ConfiguracionNotificacionEntidad, Long> {
    Optional<ConfiguracionNotificacionEntidad> findByCodigoUsuario(String codigoUsuario);
    List<ConfiguracionNotificacionEntidad> findAll();
}
