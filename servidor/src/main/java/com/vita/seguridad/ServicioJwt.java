package com.vita.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

/**
 * Firma y valida los JWT (HMAC-SHA256). La clave viene de la variable de entorno JWT_SECRETO.
 * El token lleva el código del usuario (subject), su nombre y su rol.
 */
@Service
public class ServicioJwt {

    public record UsuarioToken(String codigoUsuario, String nombre, String rol) { }

    private final SecretKey clave;
    private final long minutos;

    public ServicioJwt(@Value("${vita.jwt.secreto}") String secreto,
                       @Value("${vita.jwt.minutos}") long minutos) {
        if (secreto == null || secreto.length() < 32) {
            throw new IllegalStateException("JWT_SECRETO debe tener al menos 32 caracteres (revisa servidor/.env)");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutos = minutos;
    }

    public String generar(String codigoUsuario, String nombre, String rol) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(codigoUsuario)
                .claim("nombre", nombre)
                .claim("rol", rol)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(minutos, ChronoUnit.MINUTES)))
                .signWith(clave)
                .compact();
    }

    /** Devuelve el usuario si la firma es válida y no expiró. */
    public Optional<UsuarioToken> validar(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            return Optional.of(new UsuarioToken(c.getSubject(), c.get("nombre", String.class), c.get("rol", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
