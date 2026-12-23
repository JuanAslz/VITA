package com.vita.cita.soap;

import jakarta.xml.ws.WebFault;

/** Excepción que JAX-WS convierte en un SOAP Fault: el mensaje va en faultstring y el detalle en detail. */
@WebFault(name = "CitaFault", targetNamespace = ServicioSoapCitas.NAMESPACE)
public class CitaFault extends Exception {

    private final DetalleCitaFault detalle;

    public CitaFault(String mensaje, DetalleCitaFault detalle) {
        super(mensaje);
        this.detalle = detalle;
    }

    /** JAX-WS usa este método para escribir el detalle. */
    public DetalleCitaFault getFaultInfo() {
        return detalle;
    }
}
