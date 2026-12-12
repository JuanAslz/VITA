package com.vita.alimento.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Detalle del SOAP Fault: código de error y la lista de campos con su mensaje. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "detalleFault", propOrder = {"codigo", "errores"})
public class DetalleFault {

    private String codigo;

    @XmlElement(name = "error")
    private List<ErrorCampo> errores = new ArrayList<>();

    public DetalleFault() { }

    public DetalleFault(String codigo) {
        this.codigo = codigo;
    }

    public DetalleFault agregar(String campo, String mensaje) {
        errores.add(new ErrorCampo(campo, mensaje));
        return this;
    }

    public String getCodigo() { return codigo; }
    public List<ErrorCampo> getErrores() { return errores; }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "errorCampo", propOrder = {"campo", "mensaje"})
    public static class ErrorCampo {
        private String campo;
        private String mensaje;

        public ErrorCampo() { }

        public ErrorCampo(String campo, String mensaje) {
            this.campo = campo;
            this.mensaje = mensaje;
        }

        public String getCampo() { return campo; }
        public String getMensaje() { return mensaje; }
    }
}
