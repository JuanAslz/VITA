package com.vita.cita.soap;

import com.vita.cita.ServicioCita;
import com.vita.comun.ExcepcionNoEncontrado;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Servicio SOAP de consulta de citas. WSDL: http://localhost:8081/soap/citas?wsdl
 * No tiene lógica propia: llama al MISMO ServicioCita que usa el controlador REST.
 */
@WebService(serviceName = "ServicioCitas", portName = "CitasPort", targetNamespace = ServicioSoapCitas.NAMESPACE)
public class ServicioSoapCitas {

    public static final String NAMESPACE = "http://vita.com/soap/citas";

    private final ServicioCita servicio;

    public ServicioSoapCitas(ServicioCita servicio) {
        this.servicio = servicio;
    }

    @WebMethod(operationName = "consultarCitaPorCodigo")
    @WebResult(name = "cita")
    public CitaSoap consultarCitaPorCodigo(@WebParam(name = "codigo") String codigo) throws CitaFault {
        if (codigo == null || codigo.isBlank()) {
            throw new CitaFault("El código es obligatorio", new DetalleCitaFault("VALIDACION", ""));
        }
        try {
            return new CitaSoap(servicio.obtenerPorCodigo(codigo.trim()));
        } catch (ExcepcionNoEncontrado e) {
            throw new CitaFault(e.getMessage(), new DetalleCitaFault("NO_ENCONTRADO", codigo.trim()));
        }
    }
}
