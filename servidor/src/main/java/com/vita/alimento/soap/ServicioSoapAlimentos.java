package com.vita.alimento.soap;

import com.vita.alimento.datos.RespuestaAlimento;
import com.vita.alimento.datos.RespuestaCategoria;
import com.vita.alimento.datos.SolicitudAlimento;
import com.vita.alimento.modelo.Origen;
import com.vita.alimento.servicio.ServicioAlimento;
import com.vita.comun.ExcepcionConflicto;
import com.vita.comun.ExcepcionNoEncontrado;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.validation.ConstraintViolationException;

/**
 * Servicio SOAP para el sistema externo NutriRed.
 * WSDL: http://localhost:8081/soap/alimentos?wsdl
 *
 * No tiene lógica propia: traduce el XML y llama al MISMO ServicioAlimento que usa el REST,
 * así las reglas (validación, código único) son idénticas por los dos caminos.
 */
@WebService(serviceName = "ServicioAlimentos", portName = "AlimentosPort",
        targetNamespace = ServicioSoapAlimentos.NAMESPACE)
public class ServicioSoapAlimentos {

    public static final String NAMESPACE = "http://vita.com/soap/alimentos";

    private final ServicioAlimento servicio;

    public ServicioSoapAlimentos(ServicioAlimento servicio) {
        this.servicio = servicio;
    }

    /** Constructor vacío que exige JAX-WS para generar el WSDL; no se usa para atender. */
    public ServicioSoapAlimentos() {
        this.servicio = null;
    }

    /** Consulta un alimento real de la base por su código (p. ej. ALI-001). */
    @WebMethod(operationName = "consultarAlimento")
    @WebResult(name = "alimento")
    public AlimentoSoap consultarAlimento(@WebParam(name = "codigo") String codigo) throws AlimentoFault {
        if (codigo == null || codigo.isBlank()) {
            throw new AlimentoFault("El código es obligatorio",
                    new DetalleFault("VALIDACION").agregar("codigo", "El código es obligatorio"));
        }
        try {
            return aSoap(servicio.obtenerPorCodigo(codigo));
        } catch (ExcepcionNoEncontrado e) {
            throw new AlimentoFault(e.getMessage(), new DetalleFault("NO_ENCONTRADO").agregar("codigo", e.getMessage()));
        }
    }

    /** Registra un alimento enviado por NutriRed; queda con origen NUTRIRED y aparece en el front de VITA. */
    @WebMethod(operationName = "registrarAlimento")
    @WebResult(name = "alimento")
    public AlimentoSoap registrarAlimento(@WebParam(name = "alimento") AlimentoSoap entrada) throws AlimentoFault {
        if (entrada == null) {
            throw new AlimentoFault("No llegó el alimento", new DetalleFault("VALIDACION").agregar("alimento", "Es obligatorio"));
        }
        Long categoriaId = buscarCategoria(entrada.getCategoria());
        SolicitudAlimento solicitud = new SolicitudAlimento(entrada.getCodigo(), entrada.getNombre(), categoriaId,
                entrada.getKcal(), entrada.getProteina(), entrada.getCarbohidratos(), entrada.getGrasa(),
                entrada.getPrecioReferencial());
        try {
            return aSoap(servicio.crear(solicitud, Origen.NUTRIRED));
        } catch (ConstraintViolationException e) {
            DetalleFault detalle = new DetalleFault("VALIDACION");
            e.getConstraintViolations().forEach(v -> {
                String ruta = v.getPropertyPath().toString();
                detalle.agregar(ruta.substring(ruta.lastIndexOf('.') + 1), v.getMessage());
            });
            throw new AlimentoFault("Los datos del alimento no son válidos", detalle);
        } catch (ExcepcionConflicto e) {
            throw new AlimentoFault(e.getMessage(),
                    new DetalleFault("DUPLICADO").agregar(e.getCampo() == null ? "alimento" : e.getCampo(), e.getMessage()));
        }
    }

    private Long buscarCategoria(String codigoCategoria) throws AlimentoFault {
        if (codigoCategoria == null || codigoCategoria.isBlank()) {
            throw new AlimentoFault("La categoría es obligatoria",
                    new DetalleFault("VALIDACION").agregar("categoria", "Envía el código de categoría (PRO, CAR, LEG, FRU, VER, GRA, LAC, EXT)"));
        }
        return servicio.categorias().stream()
                .filter(c -> c.codigo().equalsIgnoreCase(codigoCategoria.trim()))
                .map(RespuestaCategoria::id)
                .findFirst()
                .orElseThrow(() -> new AlimentoFault("La categoría no existe",
                        new DetalleFault("VALIDACION").agregar("categoria", "No existe la categoría " + codigoCategoria)));
    }

    private AlimentoSoap aSoap(RespuestaAlimento r) {
        AlimentoSoap s = new AlimentoSoap();
        s.setCodigo(r.codigo());
        s.setNombre(r.nombre());
        s.setCategoria(servicio.categorias().stream()
                .filter(c -> c.id().equals(r.categoriaId())).map(RespuestaCategoria::codigo).findFirst().orElse(null));
        s.setKcal(r.kcal());
        s.setProteina(r.proteina());
        s.setCarbohidratos(r.carbohidratos());
        s.setGrasa(r.grasa());
        s.setPrecioReferencial(r.precioReferencial());
        s.setOrigen(r.origen());
        return s;
    }
}
