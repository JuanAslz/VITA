package com.vita.comun;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * Cuerpo estándar de error que devuelve toda la API.
 * {@code errores} trae un mensaje por campo cuando falla la validación,
 * para que el front lo muestre debajo de cada input.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorApi(
        Instant fecha,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> errores) {

    public static ErrorApi de(int estado, String error, String mensaje, String ruta) {
        return new ErrorApi(Instant.now(), estado, error, mensaje, ruta, Map.of());
    }

    public static ErrorApi conCampos(int estado, String error, String mensaje, String ruta, Map<String, String> errores) {
        return new ErrorApi(Instant.now(), estado, error, mensaje, ruta, errores);
    }
}
