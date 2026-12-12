package com.vita.alimento.soap;

import jakarta.xml.ws.WebFault;

/**
 * Error que el servicio SOAP devuelve como SOAP Fault (dato inválido, duplicado o inexistente).
 * El detalle lleva un código (VALIDACION, DUPLICADO, NO_ENCONTRADO) y el mensaje por campo.
 */
@WebFault(name = "AlimentoFault", targetNamespace = ServicioSoapAlimentos.NAMESPACE)
public class AlimentoFault extends Exception {

    private final DetalleFault detalle;

    public AlimentoFault(String mensaje, DetalleFault detalle) {
        super(mensaje);
        this.detalle = detalle;
    }

    public AlimentoFault(String mensaje, DetalleFault detalle, Throwable causa) {
        super(mensaje, causa);
        this.detalle = detalle;
    }

    /** Lo exige JAX-WS para serializar el detalle del Fault. */
    public DetalleFault getFaultInfo() {
        return detalle;
    }
}
