package com.vita.autenticacion;

import com.vita.autenticacion.datos.AutenticacionDatos.*;
import com.vita.comun.ExcepcionConflicto;
import com.vita.comun.ExcepcionNoAutorizado;
import com.vita.perfil.ServicioPerfil;
import com.vita.seguridad.ServicioJwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class ServicioAutenticacionImpl implements ServicioAutenticacion {

    private static final String MENSAJE_ERROR = "Usuario o contraseña incorrectos";
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final RepositorioUsuarioApp repositorio;
    private final HasherContrasena hasher;
    private final ServicioPerfil servicioPerfil;
    private final ServicioJwt servicioJwt;
    private final SecureRandom aleatorio = new SecureRandom();

    public ServicioAutenticacionImpl(RepositorioUsuarioApp repositorio, HasherContrasena hasher,
                                     ServicioPerfil servicioPerfil, ServicioJwt servicioJwt) {
        this.repositorio = repositorio;
        this.hasher = hasher;
        this.servicioPerfil = servicioPerfil;
        this.servicioJwt = servicioJwt;
    }

    @Override
    @Transactional(readOnly = true)
    public RespuestaLogin login(SolicitudLogin r) {
        UsuarioApp usuario = repositorio.findByUsuario(normalizar(r.usuario()))
                .orElseThrow(() -> new ExcepcionNoAutorizado(MENSAJE_ERROR));
        if (!hasher.matches(r.contrasena(), usuario.getHashContrasena())) {
            throw new ExcepcionNoAutorizado(MENSAJE_ERROR);
        }
        return respuesta(usuario);
    }

    @Override
    @Transactional
    public RespuestaLogin register(SolicitudRegistro r) {
        String nombreUsuario = normalizar(r.usuario());
        if (repositorio.findByUsuario(nombreUsuario).isPresent()) {
            throw new ExcepcionConflicto("usuario", "Ese usuario ya existe");
        }
        if (repositorio.findByCedula(r.cedula()).isPresent()) {
            throw new ExcepcionConflicto("cedula", "Ya existe una cuenta con esa cédula");
        }
        String codigo = nuevoCodigoUsuario();
        String nombre = r.nombre().trim();
        UsuarioApp usuario = new UsuarioApp(nombreUsuario, hasher.hash(r.contrasena()), codigo, nombre);
        usuario.setCedula(r.cedula());
        repositorio.save(usuario);
        servicioPerfil.createEmpty(codigo, nombre);
        return respuesta(usuario);
    }

    private RespuestaLogin respuesta(UsuarioApp u) {
        String token = servicioJwt.generar(u.getCodigoUsuario(), u.getNombre(), u.getRol());
        return new RespuestaLogin(token, u.getCodigoUsuario(), u.getNombre(), u.getUsuario(), u.getRol());
    }

    private String normalizar(String usuario) {
        return usuario.trim().toLowerCase();
    }

    /** Código aleatorio de 8 caracteres (p. ej. "K7PD-9FQM"), único por cuenta. */
    private String nuevoCodigoUsuario() {
        StringBuilder sb = new StringBuilder(9);
        for (int i = 0; i < 8; i++) {
            if (i == 4) sb.append('-');
            sb.append(ALFABETO.charAt(aleatorio.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }
}
