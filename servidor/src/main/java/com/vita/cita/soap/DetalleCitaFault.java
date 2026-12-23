package com.vita.cita.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Contenido de la etiqueta detail del SOAP Fault. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "detalleCitaFault", propOrder = {"tipo", "codigoConsultado"})
public class DetalleCitaFault {

    private String tipo;
    private String codigoConsultado;

    public DetalleCitaFault() { }

    public DetalleCitaFault(String tipo, String codigoConsultado) {
        this.tipo = tipo;
        this.codigoConsultado = codigoConsultado;
    }

    public String getTipo() { return tipo; }
    public String getCodigoConsultado() { return codigoConsultado; }
}
