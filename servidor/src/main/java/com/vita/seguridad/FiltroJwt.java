package com.vita.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vita.comun.ErrorApi;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Exige "Authorization: Bearer <token>" en /api/v1/** (menos el acceso y la salud).
 * Si el token es válido deja el código del usuario como atributo de la petición,
 * que los controladores leen con @RequestAttribute(FiltroJwt.CODIGO_USUARIO).
 */
public class FiltroJwt extends OncePerRequestFilter {

    public static final String CODIGO_USUARIO = "codigoUsuario";
    public static final String ROL = "rolUsuario";

    private final ServicioJwt servicioJwt;
    private final ObjectMapper mapeador;

    public FiltroJwt(ServicioJwt servicioJwt, ObjectMapper mapeador) {
        this.servicioJwt = servicioJwt;
        this.mapeador = mapeador;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String ruta = req.getRequestURI();
        return "OPTIONS".equalsIgnoreCase(req.getMethod())
                || !ruta.startsWith("/api/v1/")
                || ruta.startsWith("/api/v1/autenticacion/")
                || ruta.equals("/api/v1/salud");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
            throws ServletException, IOException {
        String cabecera = req.getHeader("Authorization");
        Optional<ServicioJwt.UsuarioToken> usuario = Optional.empty();
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            usuario = servicioJwt.validar(cabecera.substring(7));
        }
        if (usuario.isEmpty()) {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            res.setCharacterEncoding("UTF-8");
            mapeador.writeValue(res.getWriter(), ErrorApi.de(401, "Unauthorized",
                    "Tu sesión no es válida o expiró. Vuelve a iniciar sesión.", req.getRequestURI()));
            return;
        }
        req.setAttribute(CODIGO_USUARIO, usuario.get().codigoUsuario());
        req.setAttribute(ROL, usuario.get().rol());
        cadena.doFilter(req, res);
    }
}
