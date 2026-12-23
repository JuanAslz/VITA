package com.vita.comun;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global: toda excepción sale como {@link ErrorApi} con el código HTTP correcto.
 *  400 datos inválidos (con errores por campo) · 401 sin sesión · 403 sin permiso · 404 no existe · 409 duplicado o regla violada.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    /** Bean Validation en el DTO (@Valid): un mensaje por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()
                .forEach(e -> errores.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
        return respuesta(HttpStatus.BAD_REQUEST, "Revisa los datos marcados", req, errores);
    }

    /** Validación en la capa de servicio (la misma que usa el camino SOAP). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorApi> restricciones(ConstraintViolationException ex, HttpServletRequest req) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(v -> {
            String ruta = v.getPropertyPath().toString();
            String campo = ruta.contains(".") ? ruta.substring(ruta.lastIndexOf('.') + 1) : ruta;
            errores.putIfAbsent(campo, v.getMessage());
        });
        return respuesta(HttpStatus.BAD_REQUEST, "Revisa los datos marcados", req, errores);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorApi> formato(Exception ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, "El formato de los datos no es válido", req, Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorApi> argumento(IllegalArgumentException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), req, Map.of());
    }

    @ExceptionHandler(ExcepcionNoAutorizado.class)
    public ResponseEntity<ErrorApi> noAutorizado(ExcepcionNoAutorizado ex, HttpServletRequest req) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, Map.of());
    }

    /** Autenticado pero sin el rol necesario. */
    @ExceptionHandler(ExcepcionProhibido.class)
    public ResponseEntity<ErrorApi> prohibido(ExcepcionProhibido ex, HttpServletRequest req) {
        return respuesta(HttpStatus.FORBIDDEN, ex.getMessage(), req, Map.of());
    }

    @ExceptionHandler(ExcepcionNoEncontrado.class)
    public ResponseEntity<ErrorApi> noEncontrado(ExcepcionNoEncontrado ex, HttpServletRequest req) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), req, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorApi> rutaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.NOT_FOUND, "La ruta no existe", req, Map.of());
    }

    /** Duplicado o regla de negocio violada. */
    @ExceptionHandler(ExcepcionConflicto.class)
    public ResponseEntity<ErrorApi> conflicto(ExcepcionConflicto ex, HttpServletRequest req) {
        Map<String, String> errores = ex.getCampo() == null ? Map.of() : Map.of(ex.getCampo(), ex.getMessage());
        return respuesta(HttpStatus.CONFLICT, ex.getMessage(), req, errores);
    }

    /** UNIQUE / CHECK / FK de PostgreSQL que llegan por JPA: última barrera, también 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
        return conflicto(TraductorErroresBd.desdeCausa(ex), req);
    }

    @ExceptionHandler(com.vita.foto.ExcepcionIaNoDisponible.class)
    public ResponseEntity<ErrorApi> iaNoDisponible(com.vita.foto.ExcepcionIaNoDisponible ex, HttpServletRequest req) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> generico(Exception ex, HttpServletRequest req) {
        log.error("[VITA] Error no controlado en {}", req.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado", req, Map.of());
    }

    private ResponseEntity<ErrorApi> respuesta(HttpStatus estado, String mensaje, HttpServletRequest req,
                                               Map<String, String> errores) {
        return ResponseEntity.status(estado).body(ErrorApi.conCampos(
                estado.value(), estado.getReasonPhrase(), mensaje, req.getRequestURI(), errores));
    }
}
