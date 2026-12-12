package com.vita.nutricion;

import com.vita.comun.ExcepcionConflicto;
import com.vita.comun.TraductorErroresBd;
import com.vita.nutricion.datos.ComidaDatos.ItemDto;
import com.vita.nutricion.datos.ComidaDatos.SolicitudCrearComida;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Operación transaccional con JDBC: guarda la cabecera (registro_comida) y su detalle
 * (registro_comida_item) como una sola unidad. Si falla cualquier ítem (por ejemplo el CHECK
 * de gramos), se hace rollback y no queda una comida a medias.
 */
@Component
public class GuardadorComidaJdbc {

    private final DataSource dataSource;

    public GuardadorComidaJdbc(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return id de la comida creada */
    public long guardar(String codigoUsuario, SolicitudCrearComida r) {
        String sqlCabecera = """
                INSERT INTO registro_comida (codigo_usuario, fecha, clave_ranura, nombre, kcal, proteina,
                                             carbohidratos, grasa, estimado, hora)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlDetalle = "INSERT INTO registro_comida_item (registro_comida_id, nombre, gramos) VALUES (?, ?, ?)";

        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);                       // inicia la transacción
            try {
                long id;
                try (PreparedStatement ps = con.prepareStatement(sqlCabecera, new String[]{"id"})) {
                    ps.setString(1, codigoUsuario);
                    ps.setDate(2, Date.valueOf(r.fecha()));
                    ps.setString(3, r.claveRanura());
                    ps.setString(4, r.nombre().trim());
                    ps.setInt(5, r.kcal() != null ? r.kcal() : 0);
                    ps.setDouble(6, r.proteina() != null ? r.proteina() : 0);
                    ps.setDouble(7, r.carbohidratos() != null ? r.carbohidratos() : 0);
                    ps.setDouble(8, r.grasa() != null ? r.grasa() : 0);
                    ps.setBoolean(9, r.estimado());
                    ps.setString(10, r.hora());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        id = claves.getLong(1);
                    }
                }
                if (r.items() != null && !r.items().isEmpty()) {
                    try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                        for (ItemDto item : r.items()) {
                            ps.setLong(1, id);
                            ps.setString(2, item.nombre().trim());
                            ps.setDouble(3, item.gramos());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                con.commit();                               // todo bien: se confirma
                return id;
            } catch (SQLException e) {
                con.rollback();                             // algo falló: se deshace todo
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            ExcepcionConflicto conflicto = TraductorErroresBd.desdeCausa(e);
            throw conflicto;
        }
    }
}
