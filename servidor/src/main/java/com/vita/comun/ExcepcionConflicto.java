package com.vita.comun;

/**
 * Regla violada o dato duplicado: se responde 409 (REST) o un SOAP Fault.
 * {@code campo} indica qué input del formulario provocó el conflicto (puede ser null).
 */
public class ExcepcionConflicto extends RuntimeException {

    private final String campo;

    public ExcepcionConflicto(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
