package com.vita.alimento.servicio;

import com.vita.alimento.datos.RespuestaAlimento;
import com.vita.alimento.datos.RespuestaCategoria;
import com.vita.alimento.datos.SolicitudAlimento;
import com.vita.alimento.excepcion.ExcepcionAlimentoNoEncontrado;
import com.vita.alimento.mapeador.MapeadorAlimento;
import com.vita.alimento.modelo.Alimento;
import com.vita.alimento.modelo.Origen;
import com.vita.alimento.modelo.Pagina;
import com.vita.alimento.repositorio.RepositorioAlimento;
import com.vita.comun.ExcepcionConflicto;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Implementación del servicio. Depende de abstracciones (RepositorioAlimento) inyectadas por constructor.
 * @Validated hace que @Valid también se cumpla cuando llama el SOAP (no solo desde el controlador).
 */
@Service
@Validated
public class ServicioAlimentoImpl implements ServicioAlimento {

    private static final int TAMANO_MAXIMO = 50;

    private final RepositorioAlimento repositorio;
    private final MapeadorAlimento mapeador;

    public ServicioAlimentoImpl(RepositorioAlimento repositorio, MapeadorAlimento mapeador) {
        this.repositorio = repositorio;
        this.mapeador = mapeador;
    }

    @Override
    public Pagina<RespuestaAlimento> listar(String busqueda, Long categoriaId, int pagina, int tamano) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanoSeguro = Math.min(Math.max(tamano, 1), TAMANO_MAXIMO);
        Pagina<Alimento> resultado = repositorio.buscar(busqueda, categoriaId, paginaSegura, tamanoSeguro);
        return new Pagina<>(resultado.contenido().stream().map(mapeador::aRespuesta).toList(), resultado.total());
    }

    @Override
    public RespuestaAlimento obtener(Long id) {
        return mapeador.aRespuesta(buscar(id));
    }

    @Override
    public RespuestaAlimento obtenerPorCodigo(String codigo) {
        String limpio = codigo == null ? "" : codigo.trim().toUpperCase();
        return repositorio.buscarPorCodigo(limpio)
                .map(mapeador::aRespuesta)
                .orElseThrow(() -> new ExcepcionAlimentoNoEncontrado("No existe un alimento con el código " + limpio));
    }

    @Override
    public RespuestaAlimento crear(SolicitudAlimento solicitud, Origen origen) {
        Alimento nuevo = mapeador.aModelo(solicitud);
        validarReglas(nuevo, null);
        nuevo.setOrigen(origen == null ? Origen.VITA : origen);
        return mapeador.aRespuesta(repositorio.insertar(nuevo));
    }

    @Override
    public RespuestaAlimento actualizar(Long id, SolicitudAlimento solicitud) {
        Alimento existente = buscar(id);
        mapeador.copiar(solicitud, existente);
        validarReglas(existente, id);
        return mapeador.aRespuesta(repositorio.actualizar(existente));
    }

    @Override
    public void eliminar(Long id) {
        if (!repositorio.eliminar(id)) {
            throw new ExcepcionAlimentoNoEncontrado("No existe el alimento " + id);
        }
    }

    @Override
    public List<RespuestaCategoria> categorias() {
        return repositorio.listarCategorias().stream().map(mapeador::aRespuesta).toList();
    }

    private Alimento buscar(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new ExcepcionAlimentoNoEncontrado("No existe el alimento " + id));
    }

    /** Reglas que necesitan consultar la base (la UNIQUE de la BD queda como última barrera). */
    private void validarReglas(Alimento a, Long idActual) {
        if (!repositorio.existeCategoria(a.getCategoriaId())) {
            throw new ExcepcionConflicto("categoriaId", "La categoría no existe");
        }
        if (repositorio.existeCodigo(a.getCodigo(), idActual)) {
            throw new ExcepcionConflicto("codigo", "Ya existe un alimento con el código " + a.getCodigo());
        }
    }
}
