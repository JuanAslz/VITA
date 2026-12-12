package com.vita.autenticacion.datos;

import com.vita.comun.CedulaValida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO de entrada y salida del acceso. La contraseña nunca sale en una respuesta. */
public final class AutenticacionDatos {
    private AutenticacionDatos() { }

    public record SolicitudLogin(
            @NotBlank(message = "Escribe tu usuario") String usuario,
            @NotBlank(message = "Escribe tu contraseña") String contrasena) { }

    public record SolicitudRegistro(
            @NotBlank(message = "Escribe un usuario")
            @Size(min = 3, max = 30, message = "Entre 3 y 30 caracteres")
            @Pattern(regexp = "^[a-zA-Z0-9_.]+$", message = "Solo letras, números, punto o guion bajo")
            String usuario,
            @NotBlank(message = "Escribe una contraseña")
            @Size(min = 4, max = 100, message = "Mínimo 4 caracteres")
            String contrasena,
            @NotBlank(message = "Escribe tu nombre")
            @Size(max = 60, message = "Máximo 60 caracteres")
            String nombre,
            @NotBlank(message = "Escribe tu cédula")
            @Pattern(regexp = "\\d{10}", message = "Debe tener 10 dígitos")
            @CedulaValida
            String cedula) { }

    /** El front guarda el token y lo envía como "Authorization: Bearer ...". */
    public record RespuestaLogin(String token, String codigo, String nombre, String usuario, String rol) { }
}
