package com.vita.comun;

/** Credenciales incorrectas o token ausente/inválido: se responde 401. */
public class ExcepcionNoAutorizado extends RuntimeException {
    public ExcepcionNoAutorizado(String mensaje) {
        super(mensaje);
    }
}
