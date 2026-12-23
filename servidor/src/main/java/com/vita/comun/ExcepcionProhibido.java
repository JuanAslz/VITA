package com.vita.comun;

/** El usuario está autenticado pero su rol no tiene permiso: se responde 403. */
public class ExcepcionProhibido extends RuntimeException {
    public ExcepcionProhibido(String mensaje) {
        super(mensaje);
    }
}
