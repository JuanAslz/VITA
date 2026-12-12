-- =====================================================================
-- VITA - consultas.sql
-- Consultas de revisión sobre la base vitadb (abrir en DBeaver y ejecutar una por una).
-- =====================================================================

-- 1. Filas por tabla (la semilla deja 5 o más en cada una)
SELECT relname AS tabla, n_live_tup AS filas
  FROM pg_stat_user_tables
 ORDER BY relname;

-- 2. Catálogo de alimentos con su categoría (JOIN con la tabla relacionada)
SELECT a.codigo, a.nombre, c.nombre AS categoria, a.kcal, a.proteina, a.carbohidratos, a.grasa,
       a.precio_referencial, a.origen
  FROM alimento a
  JOIN categoria_alimento c ON c.id = a.categoria_id
 ORDER BY a.codigo;

-- 3. Alimentos que llegaron del sistema externo NutriRed (SOAP)
SELECT codigo, nombre, creado_en
  FROM alimento
 WHERE origen = 'NUTRIRED'
 ORDER BY creado_en DESC;

-- 4. Cuántos alimentos hay por categoría y precio promedio
SELECT c.nombre AS categoria, count(a.id) AS alimentos, round(avg(a.precio_referencial), 2) AS precio_promedio
  FROM categoria_alimento c
  LEFT JOIN alimento a ON a.categoria_id = c.id
 GROUP BY c.nombre
 ORDER BY alimentos DESC;

-- 5. Búsqueda por nombre (usa el índice idx_alimento_nombre sobre lower(nombre))
EXPLAIN SELECT * FROM alimento WHERE lower(nombre) LIKE 'pollo%';

-- 6. Usuarios y su perfil (la contraseña nunca se guarda: solo el hash PBKDF2)
SELECT u.codigo_usuario, u.usuario, u.nombre, u.cedula, u.rol, p.peso_kg, p.meta_kg, p.confirmado
  FROM usuario_app u
  LEFT JOIN perfil p ON p.codigo_usuario = u.codigo_usuario
 ORDER BY u.codigo_usuario;

-- 7. Comidas registradas hoy con su detalle (cabecera + ítems)
SELECT r.codigo_usuario, r.nombre AS comida, r.hora, r.kcal, i.nombre AS alimento, i.gramos
  FROM registro_comida r
  JOIN registro_comida_item i ON i.registro_comida_id = r.id
 WHERE r.fecha = CURRENT_DATE
 ORDER BY r.codigo_usuario, r.hora;

-- 8. Calorías por día de Juan (últimos 7 días)
SELECT fecha, sum(kcal) AS kcal, round(sum(proteina), 1) AS proteina_g
  FROM registro_comida
 WHERE codigo_usuario = 'USR-0001' AND fecha >= CURRENT_DATE - 7
 GROUP BY fecha
 ORDER BY fecha;

-- 9. Evolución de peso
SELECT codigo_usuario, fecha, kg
  FROM registro_peso
 ORDER BY codigo_usuario, fecha;

-- 10. Carga máxima por ejercicio y sesión
SELECT s.codigo_usuario, s.fecha, e.nombre AS ejercicio, max(r.kg) AS kg_maximo
  FROM registro_serie r
  JOIN sesion_entreno s ON s.id = r.sesion_id
  JOIN ejercicio e ON e.clave_ejercicio = r.clave_ejercicio
 GROUP BY s.codigo_usuario, s.fecha, e.nombre
 ORDER BY s.fecha, e.nombre;

-- 11. Restricciones de la tabla alimento (PK, UNIQUE, FK y CHECK)
SELECT conname AS restriccion, pg_get_constraintdef(oid) AS definicion
  FROM pg_constraint
 WHERE conrelid = 'alimento'::regclass
 ORDER BY conname;

-- 12. La base rechaza datos inválidos (cada una debe FALLAR):
-- INSERT INTO alimento (codigo, nombre, categoria_id, kcal, proteina, carbohidratos, grasa, precio_referencial)
--   VALUES ('ALI-001', 'Duplicado', 1, 100, 10, 10, 10, 1);          -- uq_alimento_codigo
-- INSERT INTO alimento (codigo, nombre, categoria_id, kcal, proteina, carbohidratos, grasa, precio_referencial)
--   VALUES ('ALI-990', 'Imposible', 1, 100, 60, 50, 10, 1);          -- ck_alimento_macros
-- INSERT INTO alimento (codigo, nombre, categoria_id, kcal, proteina, carbohidratos, grasa, precio_referencial)
--   VALUES ('X-1', 'Código malo', 1, 100, 1, 1, 1, 1);               -- ck_alimento_codigo

-- 13. Transacción: comida con su detalle; si un ítem falla, se deshace todo
BEGIN;
INSERT INTO registro_comida (codigo_usuario, fecha, clave_ranura, nombre, kcal, proteina, carbohidratos, grasa)
VALUES ('USR-0001', CURRENT_DATE, 'c4', 'Prueba de transacción', 100, 1, 20, 1);
INSERT INTO registro_comida_item (registro_comida_id, nombre, gramos)
VALUES (currval(pg_get_serial_sequence('registro_comida', 'id')), 'Manzana', 150);
ROLLBACK;   -- cambia a COMMIT para guardarla
