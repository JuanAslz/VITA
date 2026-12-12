package com.vita.alimento.servicio;

import com.vita.alimento.datos.RespuestaAlimento;
import com.vita.alimento.datos.RespuestaCategoria;
import com.vita.alimento.datos.SolicitudAlimento;
import com.vita.alimento.modelo.Origen;
import com.vita.alimento.modelo.Pagina;
import jakarta.validation.Valid;

import java.util.List;

/**
 * Reglas de negocio del catálogo de alimentos.
 * La usan el controlador REST y el servicio SOAP: una sola lógica para los dos caminos.
 */
public interface ServicioAlimento {

    Pagina<RespuestaAlimento> listar(String busqueda, Long categoriaId, int pagina, int tamano);

    RespuestaAlimento obtener(Long id);

    RespuestaAlimento obtenerPorCodigo(String codigo);

    RespuestaAlimento crear(@Valid SolicitudAlimento solicitud, Origen origen);

    RespuestaAlimento actualizar(Long id, @Valid SolicitudAlimento solicitud);

    void eliminar(Long id);

    List<RespuestaCategoria> categorias();
}
