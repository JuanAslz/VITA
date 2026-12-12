package com.vita.alimento.excepcion;

import com.vita.comun.ExcepcionNoEncontrado;

/** El alimento pedido no existe: REST responde 404 y SOAP devuelve un Fault. */
public class ExcepcionAlimentoNoEncontrado extends ExcepcionNoEncontrado {
    public ExcepcionAlimentoNoEncontrado(String mensaje) {
        super(mensaje);
    }
}
