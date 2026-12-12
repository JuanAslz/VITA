package com.vita.comun;

/** Se lanza cuando un recurso solicitado no existe. */
public class ExcepcionNoEncontrado extends RuntimeException {
    public ExcepcionNoEncontrado(String message) {
        super(message);
    }
}
