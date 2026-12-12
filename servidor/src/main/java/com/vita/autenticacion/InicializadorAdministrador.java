package com.vita.autenticacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Al arrancar, asigna al administrador la contraseña de ADMIN_CONTRASENA (archivo .env).
 * Así la clave del administrador nunca está en el código ni en bd.sql.
 */
@Component
class InicializadorAdministrador implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorAdministrador.class);

    private final RepositorioUsuarioApp repositorio;
    private final HasherContrasena hasher;
    private final String usuarioAdmin;
    private final String contrasenaAdmin;

    InicializadorAdministrador(RepositorioUsuarioApp repositorio, HasherContrasena hasher,
                               @Value("${vita.admin.usuario}") String usuarioAdmin,
                               @Value("${vita.admin.contrasena}") String contrasenaAdmin) {
        this.repositorio = repositorio;
        this.hasher = hasher;
        this.usuarioAdmin = usuarioAdmin;
        this.contrasenaAdmin = contrasenaAdmin;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (contrasenaAdmin == null || contrasenaAdmin.isBlank()) {
            log.warn("[VITA] ADMIN_CONTRASENA está vacía: el administrador no podrá iniciar sesión.");
            return;
        }
        repositorio.findByUsuario(usuarioAdmin).ifPresentOrElse(u -> {
            if (!hasher.matches(contrasenaAdmin, u.getHashContrasena())) {
                u.setHashContrasena(hasher.hash(contrasenaAdmin));
                u.setRol("ADMIN");
                repositorio.save(u);
                log.info("[VITA] Contraseña del administrador '{}' tomada de la variable de entorno.", usuarioAdmin);
            }
        }, () -> log.warn("[VITA] No existe el administrador '{}'. Corre base-de-datos/bd.sql.", usuarioAdmin));
    }
}
