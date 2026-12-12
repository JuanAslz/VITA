package com.vita.alimento.repositorio;

import com.vita.alimento.modelo.Alimento;
import com.vita.alimento.modelo.Categoria;
import com.vita.alimento.modelo.Origen;
import com.vita.alimento.modelo.Pagina;
import com.vita.comun.ExcepcionConflicto;
import com.vita.comun.TraductorErroresBd;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio con JDBC puro: DataSource + PreparedStatement (nunca se concatenan datos del usuario
 * en el SQL, así se evita la inyección SQL). try-with-resources cierra conexión, sentencia y resultado.
 */
@Repository
public class JdbcRepositorioAlimento implements RepositorioAlimento {

    private static final String SELECT_BASE = """
            SELECT a.id, a.codigo, a.nombre, a.categoria_id, c.nombre AS categoria_nombre,
                   a.kcal, a.proteina, a.carbohidratos, a.grasa, a.precio_referencial,
                   a.origen, a.creado_en, a.actualizado_en
              FROM alimento a
              JOIN categoria_alimento c ON c.id = a.categoria_id
            """;

    /** Filtros opcionales: si el parámetro es NULL la condición no filtra. */
    private static final String FILTRO = """
             WHERE (CAST(? AS VARCHAR) IS NULL OR lower(a.nombre) LIKE ? OR lower(a.codigo) LIKE ?)
               AND (CAST(? AS BIGINT) IS NULL OR a.categoria_id = ?)
            """;

    private final DataSource dataSource;

    public JdbcRepositorioAlimento(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Pagina<Alimento> buscar(String texto, Long categoriaId, int pagina, int tamano) {
        String patron = (texto == null || texto.isBlank()) ? null : "%" + texto.trim().toLowerCase() + "%";
        String sqlTotal = "SELECT count(*) FROM alimento a" + FILTRO;
        String sqlPagina = SELECT_BASE + FILTRO + " ORDER BY a.nombre LIMIT ? OFFSET ?";
        try (Connection con = dataSource.getConnection()) {
            long total;
            try (PreparedStatement ps = con.prepareStatement(sqlTotal)) {
                ponerFiltro(ps, patron, categoriaId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            List<Alimento> lista = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sqlPagina)) {
                int i = ponerFiltro(ps, patron, categoriaId);
                ps.setInt(i++, tamano);
                ps.setInt(i, pagina * tamano);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapear(rs));
                }
            }
            return new Pagina<>(lista, total);
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    private int ponerFiltro(PreparedStatement ps, String patron, Long categoriaId) throws SQLException {
        ps.setString(1, patron);
        ps.setString(2, patron);
        ps.setString(3, patron);
        if (categoriaId == null) {
            ps.setNull(4, Types.BIGINT);
            ps.setNull(5, Types.BIGINT);
        } else {
            ps.setLong(4, categoriaId);
            ps.setLong(5, categoriaId);
        }
        return 6;
    }

    @Override
    public Optional<Alimento> buscarPorId(Long id) {
        return buscarUno(SELECT_BASE + " WHERE a.id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<Alimento> buscarPorCodigo(String codigo) {
        return buscarUno(SELECT_BASE + " WHERE a.codigo = ?", ps -> ps.setString(1, codigo));
    }

    @Override
    public boolean existeCodigo(String codigo, Long excluirId) {
        String sql = "SELECT 1 FROM alimento WHERE codigo = ? AND (CAST(? AS BIGINT) IS NULL OR id <> ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (excluirId == null) {
                ps.setNull(2, Types.BIGINT);
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(2, excluirId);
                ps.setLong(3, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public Alimento insertar(Alimento a) {
        String sql = """
                INSERT INTO alimento (codigo, nombre, categoria_id, kcal, proteina, carbohidratos, grasa,
                                      precio_referencial, origen)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
            ponerCampos(ps, a);
            ps.setString(9, a.getOrigen().name());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return buscarPorId(claves.getLong(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public Alimento actualizar(Alimento a) {
        String sql = """
                UPDATE alimento
                   SET codigo = ?, nombre = ?, categoria_id = ?, kcal = ?, proteina = ?, carbohidratos = ?,
                       grasa = ?, precio_referencial = ?, actualizado_en = CURRENT_TIMESTAMP
                 WHERE id = ?
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerCampos(ps, a);
            ps.setLong(9, a.getId());
            ps.executeUpdate();
            return buscarPorId(a.getId()).orElseThrow();
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public boolean eliminar(Long id) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM alimento WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public List<Alimento> listarTodos() {
        List<Alimento> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY a.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
            return lista;
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT id, codigo, nombre FROM categoria_alimento ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Categoria(rs.getLong("id"), rs.getString("codigo"), rs.getString("nombre")));
            return lista;
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    @Override
    public boolean existeCategoria(Long id) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM categoria_alimento WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    // ----------------------------------------------------------------------

    private interface Parametros { void poner(PreparedStatement ps) throws SQLException; }

    private Optional<Alimento> buscarUno(String sql, Parametros parametros) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            parametros.poner(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw errorDeDatos(e);
        }
    }

    private void ponerCampos(PreparedStatement ps, Alimento a) throws SQLException {
        ps.setString(1, a.getCodigo());
        ps.setString(2, a.getNombre());
        ps.setLong(3, a.getCategoriaId());
        ps.setBigDecimal(4, a.getKcal());
        ps.setBigDecimal(5, a.getProteina());
        ps.setBigDecimal(6, a.getCarbohidratos());
        ps.setBigDecimal(7, a.getGrasa());
        ps.setBigDecimal(8, a.getPrecioReferencial());
    }

    private Alimento mapear(ResultSet rs) throws SQLException {
        Alimento a = new Alimento();
        a.setId(rs.getLong("id"));
        a.setCodigo(rs.getString("codigo"));
        a.setNombre(rs.getString("nombre"));
        a.setCategoriaId(rs.getLong("categoria_id"));
        a.setCategoriaNombre(rs.getString("categoria_nombre"));
        a.setKcal(rs.getBigDecimal("kcal"));
        a.setProteina(rs.getBigDecimal("proteina"));
        a.setCarbohidratos(rs.getBigDecimal("carbohidratos"));
        a.setGrasa(rs.getBigDecimal("grasa"));
        a.setPrecioReferencial(rs.getBigDecimal("precio_referencial"));
        a.setOrigen(Origen.valueOf(rs.getString("origen")));
        Timestamp creado = rs.getTimestamp("creado_en");
        Timestamp actualizado = rs.getTimestamp("actualizado_en");
        a.setCreadoEn(creado == null ? null : creado.toLocalDateTime());
        a.setActualizadoEn(actualizado == null ? null : actualizado.toLocalDateTime());
        return a;
    }

    /** Restricciones violadas (UNIQUE/CHECK/FK) -> 409; cualquier otro fallo de BD -> 500. */
    private RuntimeException errorDeDatos(SQLException e) {
        ExcepcionConflicto conflicto = TraductorErroresBd.traducir(e);
        return conflicto != null ? conflicto : new IllegalStateException("Error de base de datos", e);
    }
}
