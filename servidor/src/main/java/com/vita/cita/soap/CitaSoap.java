package com.vita.cita.soap;

import com.vita.cita.datos.RespuestaCita;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Cita tal como viaja en el XML. El SOAP no pide inicio de sesión,
 * por eso no incluye la cédula del paciente (dato personal).
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "cita", propOrder = {"codigo", "pacienteNombre", "fechaHora", "duracionMin", "estado", "odontologo"})
public class CitaSoap {

    private String codigo;
    private String pacienteNombre;
    private String fechaHora;
    private Integer duracionMin;
    private String estado;
    private String odontologo;

    /** JAXB exige un constructor vacío. */
    public CitaSoap() { }

    public CitaSoap(RespuestaCita c) {
        this.codigo = c.codigo();
        this.pacienteNombre = c.pacienteNombre();
        this.fechaHora = c.fechaHora().toString();
        this.duracionMin = c.duracionMin();
        this.estado = c.estado();
        this.odontologo = c.odontologoNombre();
    }
}
