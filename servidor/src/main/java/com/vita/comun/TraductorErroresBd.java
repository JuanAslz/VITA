package com.vita.comun;

import java.sql.SQLException;
import java.util.Map;

/**
 * Traduce una violación de restricción de PostgreSQL (la última barrera de validación)
 * a una {@link ExcepcionConflicto} con un mensaje claro y el campo afectado.
 *
 * Códigos SQLState de PostgreSQL:
 *  23505 unique_violation, 23503 foreign_key_violation, 23514 check_violation, 23502 not_null_violation.
 */
public final class TraductorErroresBd {

    private TraductorErroresBd() { }

    /** restricción -> [campo, mensaje] */
    private static final Map<String, String[]> RESTRICCIONES = Map.ofEntries(
            Map.entry("uq_alimento_codigo", new String[]{"codigo", "Ya existe un alimento con ese código"}),
            Map.entry("ck_alimento_codigo", new String[]{"codigo", "El código debe tener el formato ALI-000"}),
            Map.entry("ck_alimento_macros", new String[]{"macrosCoherentes", "Proteína, carbohidratos y grasa no pueden sumar más de 100 g"}),
            Map.entry("ck_alimento_kcal", new String[]{"kcal", "Las kcal deben estar entre 0 y 900"}),
            Map.entry("fk_alimento_categoria", new String[]{"categoriaId", "La categoría no existe"}),
            Map.entry("fk_receta_ingrediente_alimento", new String[]{null, "No se puede eliminar: el alimento se usa en una receta"}),
            Map.entry("uq_usuario_app_usuario", new String[]{"usuario", "Ese usuario ya existe"}),
            Map.entry("uq_usuario_app_cedula", new String[]{"cedula", "Ya existe una cuenta con esa cédula"}),
            Map.entry("ck_registro_comida_item_gramos", new String[]{"items", "Cada alimento debe tener entre 1 y 5000 g"}),
            Map.entry("uq_registro_peso_usuario_fecha", new String[]{"fecha", "Ya registraste un peso ese día"}),
            Map.entry("uq_cita_codigo", new String[]{"codigo", "Ya existe una cita con ese código"}),
            Map.entry("uq_cita_odontologo_agenda", new String[]{"fechaHora", "El odontólogo ya tiene una cita agendada en esa fecha y hora"}),
            Map.entry("fk_cita_odontologo", new String[]{"odontologoId", "El odontólogo no existe"}),
            Map.entry("ck_cita_codigo", new String[]{"codigo", "Usa el formato CIT-0001"}),
            Map.entry("ck_cita_cedula", new String[]{"cedula", "La cédula debe tener 10 dígitos"}),
            Map.entry("ck_cita_duracion", new String[]{"duracionMin", "La duración debe estar entre 15 y 120 minutos"}),
            Map.entry("ck_cita_estado", new String[]{"estado", "Debe ser AGENDADA, ATENDIDA o CANCELADA"}));

    public static ExcepcionConflicto traducir(SQLException e) {
        String estado = e.getSQLState();
        String mensaje = e.getMessage() == null ? "" : e.getMessage();
        for (var entrada : RESTRICCIONES.entrySet()) {
            if (mensaje.contains(entrada.getKey())) {
                return new ExcepcionConflicto(entrada.getValue()[0], entrada.getValue()[1]);
            }
        }
        if ("23505".equals(estado)) return new ExcepcionConflicto(null, "El registro ya existe");
        if ("23503".equals(estado)) return new ExcepcionConflicto(null, "El registro está relacionado con otros datos");
        if ("23514".equals(estado)) return new ExcepcionConflicto(null, "El dato viola una regla de la base de datos");
        return null;
    }

    /** Busca una SQLException dentro de la cadena de causas (sirve también para errores de JPA). */
    public static ExcepcionConflicto desdeCausa(Throwable t) {
        while (t != null) {
            if (t instanceof SQLException sql) {
                ExcepcionConflicto c = traducir(sql);
                if (c != null) return c;
            }
            t = t.getCause();
        }
        return new ExcepcionConflicto(null, "El dato viola una regla de la base de datos");
    }
}
