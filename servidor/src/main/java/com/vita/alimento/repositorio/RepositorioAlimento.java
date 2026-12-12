package com.vita.alimento.repositorio;

import com.vita.alimento.modelo.Alimento;
import com.vita.alimento.modelo.Categoria;
import com.vita.alimento.modelo.Pagina;

import java.util.List;
import java.util.Optional;

/** Acceso a datos del catálogo de alimentos. El servicio depende de esta abstracción, no de JDBC. */
public interface RepositorioAlimento {

    Pagina<Alimento> buscar(String texto, Long categoriaId, int pagina, int tamano);

    Optional<Alimento> buscarPorId(Long id);

    Optional<Alimento> buscarPorCodigo(String codigo);

    boolean existeCodigo(String codigo, Long excluirId);

    Alimento insertar(Alimento alimento);

    Alimento actualizar(Alimento alimento);

    boolean eliminar(Long id);

    /** Todos los alimentos, para calcular macros de recetas. */
    List<Alimento> listarTodos();

    List<Categoria> listarCategorias();

    boolean existeCategoria(Long id);
}
