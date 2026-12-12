package com.vita.foto;

/** La IA no está configurada o no respondió: se devuelve 503 con un mensaje claro. */
public class ExcepcionIaNoDisponible extends RuntimeException {
    public ExcepcionIaNoDisponible(String mensaje) {
        super(mensaje);
    }
}
