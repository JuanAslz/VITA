-- =====================================================================
-- VITA - bd.sql
-- Esquema completo y semilla (5 o más registros por tabla).
-- Corre desde cero:  psql -U vita -h localhost -d vitadb -f bd.sql
-- Antes, una sola vez como superusuario:  psql -U postgres -f crear-base.sql
-- Las contraseñas reales NO están aquí: la del administrador se toma del
-- archivo servidor/.env (ADMIN_CONTRASENA) al arrancar el servidor.
-- =====================================================================

SET client_encoding = 'UTF8';

-- Se borran en orden inverso a las dependencias para poder volver a correrlo.
DROP TABLE IF EXISTS configuracion_notificacion, suscripcion_push, registro_agua, registro_peso,
  registro_serie, plan_dia, sesion_entreno, ejercicio_sustitucion, ejercicio,
  registro_comida_item, registro_comida, ranura_comida, receta_ingrediente, receta,
  alimento, categoria_alimento, perfil, usuario_app CASCADE;

-- ---------------------------------------------------------------------
-- 1. Usuarios y perfil
-- ---------------------------------------------------------------------
CREATE TABLE usuario_app (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    usuario          VARCHAR(30)  NOT NULL,
    hash_contrasena  VARCHAR(300) NOT NULL,
    codigo_usuario   VARCHAR(20)  NOT NULL,
    nombre           VARCHAR(60)  NOT NULL,
    cedula           VARCHAR(10),
    rol              VARCHAR(10)  NOT NULL DEFAULT 'USUARIO',
    creado_en        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario_app PRIMARY KEY (id),
    CONSTRAINT uq_usuario_app_usuario UNIQUE (usuario),
    CONSTRAINT uq_usuario_app_codigo UNIQUE (codigo_usuario),
    CONSTRAINT uq_usuario_app_cedula UNIQUE (cedula),
    CONSTRAINT ck_usuario_app_usuario CHECK (usuario ~ '^[a-z0-9_.]{3,30}$'),
    CONSTRAINT ck_usuario_app_cedula CHECK (cedula ~ '^[0-9]{10}$'),
    CONSTRAINT ck_usuario_app_rol CHECK (rol IN ('ADMIN', 'USUARIO'))
);

CREATE TABLE perfil (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario   VARCHAR(20)  NOT NULL,
    nombre           VARCHAR(60),
    sexo             VARCHAR(1),
    actividad        VARCHAR(12),
    edad             INTEGER,
    altura_cm        INTEGER,
    peso_kg          NUMERIC(5,1),
    meta_kg          NUMERIC(5,1),
    meta_agua_ml     INTEGER      NOT NULL DEFAULT 2500,
    confirmado       BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_perfil PRIMARY KEY (id),
    CONSTRAINT uq_perfil_codigo_usuario UNIQUE (codigo_usuario),
    CONSTRAINT fk_perfil_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_perfil_sexo CHECK (sexo IN ('h', 'm')),
    CONSTRAINT ck_perfil_actividad CHECK (actividad IN ('sedentaria', 'ligera', 'moderada', 'alta', 'muy-alta')),
    CONSTRAINT ck_perfil_edad CHECK (edad BETWEEN 10 AND 100),
    CONSTRAINT ck_perfil_altura CHECK (altura_cm BETWEEN 100 AND 230),
    CONSTRAINT ck_perfil_peso CHECK (peso_kg BETWEEN 20 AND 400),
    CONSTRAINT ck_perfil_meta CHECK (meta_kg BETWEEN 20 AND 400),
    CONSTRAINT ck_perfil_meta_agua CHECK (meta_agua_ml BETWEEN 500 AND 10000)
);

-- ---------------------------------------------------------------------
-- 2. Catálogo de alimentos (entidad principal del CRUD)
-- ---------------------------------------------------------------------
CREATE TABLE categoria_alimento (
    id      BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo  VARCHAR(3)  NOT NULL,
    nombre  VARCHAR(40) NOT NULL,
    CONSTRAINT pk_categoria_alimento PRIMARY KEY (id),
    CONSTRAINT uq_categoria_alimento_codigo UNIQUE (codigo),
    CONSTRAINT uq_categoria_alimento_nombre UNIQUE (nombre),
    CONSTRAINT ck_categoria_alimento_codigo CHECK (codigo ~ '^[A-Z]{3}$')
);

CREATE TABLE alimento (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo              VARCHAR(10)   NOT NULL,
    nombre              VARCHAR(80)   NOT NULL,
    categoria_id        BIGINT        NOT NULL,
    kcal                NUMERIC(6,1)  NOT NULL,
    proteina            NUMERIC(5,1)  NOT NULL,
    carbohidratos       NUMERIC(5,1)  NOT NULL,
    grasa               NUMERIC(5,1)  NOT NULL,
    precio_referencial  NUMERIC(10,2) NOT NULL,
    origen              VARCHAR(10)   NOT NULL DEFAULT 'VITA',
    creado_en           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en      TIMESTAMP,
    CONSTRAINT pk_alimento PRIMARY KEY (id),
    CONSTRAINT uq_alimento_codigo UNIQUE (codigo),
    CONSTRAINT fk_alimento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria_alimento (id),
    CONSTRAINT ck_alimento_codigo CHECK (codigo ~ '^ALI-[0-9]{3,6}$'),
    CONSTRAINT ck_alimento_kcal CHECK (kcal BETWEEN 0 AND 900),
    CONSTRAINT ck_alimento_proteina CHECK (proteina BETWEEN 0 AND 100),
    CONSTRAINT ck_alimento_carbohidratos CHECK (carbohidratos BETWEEN 0 AND 100),
    CONSTRAINT ck_alimento_grasa CHECK (grasa BETWEEN 0 AND 100),
    CONSTRAINT ck_alimento_macros CHECK (proteina + carbohidratos + grasa <= 100),
    CONSTRAINT ck_alimento_precio CHECK (precio_referencial >= 0),
    CONSTRAINT ck_alimento_origen CHECK (origen IN ('VITA', 'NUTRIRED'))
);
-- Búsqueda por nombre sin importar mayúsculas (usada en el listado y en el buscador)
CREATE INDEX idx_alimento_nombre ON alimento (lower(nombre));
CREATE INDEX idx_alimento_categoria ON alimento (categoria_id);

CREATE TABLE receta (
    id         BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre     VARCHAR(80) NOT NULL,
    porciones  INTEGER     NOT NULL DEFAULT 1,
    CONSTRAINT pk_receta PRIMARY KEY (id),
    CONSTRAINT uq_receta_nombre UNIQUE (nombre),
    CONSTRAINT ck_receta_porciones CHECK (porciones BETWEEN 1 AND 20)
);

CREATE TABLE receta_ingrediente (
    id           BIGINT GENERATED ALWAYS AS IDENTITY,
    receta_id    BIGINT       NOT NULL,
    alimento_id  BIGINT       NOT NULL,
    nombre       VARCHAR(80)  NOT NULL,
    gramos       NUMERIC(7,1) NOT NULL,
    nota         VARCHAR(60),
    CONSTRAINT pk_receta_ingrediente PRIMARY KEY (id),
    CONSTRAINT fk_receta_ingrediente_receta FOREIGN KEY (receta_id) REFERENCES receta (id) ON DELETE CASCADE,
    CONSTRAINT fk_receta_ingrediente_alimento FOREIGN KEY (alimento_id) REFERENCES alimento (id),
    CONSTRAINT ck_receta_ingrediente_gramos CHECK (gramos > 0 AND gramos <= 5000)
);

-- ---------------------------------------------------------------------
-- 3. Registro de comidas (cabecera + detalle, se guarda en una transacción)
-- ---------------------------------------------------------------------
CREATE TABLE ranura_comida (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20) NOT NULL,
    clave_ranura    VARCHAR(2)  NOT NULL,
    nombre          VARCHAR(30) NOT NULL,
    hora            VARCHAR(5)  NOT NULL,
    orden           INTEGER     NOT NULL,
    CONSTRAINT pk_ranura_comida PRIMARY KEY (id),
    CONSTRAINT uq_ranura_comida_usuario_clave UNIQUE (codigo_usuario, clave_ranura),
    CONSTRAINT fk_ranura_comida_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_ranura_comida_clave CHECK (clave_ranura IN ('c1', 'c2', 'c3', 'c4', 'c5')),
    CONSTRAINT ck_ranura_comida_hora CHECK (hora ~ '^([01][0-9]|2[0-3]):[0-5][0-9]$'),
    CONSTRAINT ck_ranura_comida_orden CHECK (orden BETWEEN 0 AND 4)
);

CREATE TABLE registro_comida (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20)  NOT NULL,
    fecha           DATE         NOT NULL,
    clave_ranura    VARCHAR(2)   NOT NULL,
    nombre          VARCHAR(60)  NOT NULL,
    kcal            INTEGER      NOT NULL,
    proteina        NUMERIC(6,1) NOT NULL,
    carbohidratos   NUMERIC(6,1) NOT NULL,
    grasa           NUMERIC(6,1) NOT NULL,
    estimado        BOOLEAN      NOT NULL DEFAULT FALSE,
    hora            VARCHAR(5),
    creado_en       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_registro_comida PRIMARY KEY (id),
    CONSTRAINT fk_registro_comida_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_registro_comida_clave CHECK (clave_ranura IN ('c1', 'c2', 'c3', 'c4', 'c5')),
    CONSTRAINT ck_registro_comida_kcal CHECK (kcal BETWEEN 0 AND 6000),
    CONSTRAINT ck_registro_comida_macros CHECK (proteina >= 0 AND carbohidratos >= 0 AND grasa >= 0),
    CONSTRAINT ck_registro_comida_hora CHECK (hora IS NULL OR hora ~ '^([01][0-9]|2[0-3]):[0-5][0-9]$')
);
CREATE INDEX idx_registro_comida_usuario_fecha ON registro_comida (codigo_usuario, fecha);

CREATE TABLE registro_comida_item (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY,
    registro_comida_id  BIGINT       NOT NULL,
    nombre              VARCHAR(80)  NOT NULL,
    gramos              NUMERIC(7,1) NOT NULL,
    CONSTRAINT pk_registro_comida_item PRIMARY KEY (id),
    CONSTRAINT fk_registro_comida_item_registro FOREIGN KEY (registro_comida_id) REFERENCES registro_comida (id) ON DELETE CASCADE,
    CONSTRAINT ck_registro_comida_item_gramos CHECK (gramos > 0 AND gramos <= 5000)
);

-- ---------------------------------------------------------------------
-- 4. Entrenamiento
-- ---------------------------------------------------------------------
CREATE TABLE ejercicio (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    dia_id           VARCHAR(10)   NOT NULL,
    clave_ejercicio  VARCHAR(40)   NOT NULL,
    orden            INTEGER       NOT NULL,
    nombre           VARCHAR(60)   NOT NULL,
    grupo            VARCHAR(60),
    tecnica          VARCHAR(1000),
    series           VARCHAR(10),
    reps             VARCHAR(30),
    descanso         VARCHAR(20),
    casa             VARCHAR(1000),
    CONSTRAINT pk_ejercicio PRIMARY KEY (id),
    CONSTRAINT uq_ejercicio_clave UNIQUE (clave_ejercicio),
    CONSTRAINT ck_ejercicio_dia CHECK (dia_id IN ('lunes', 'martes', 'miercoles', 'jueves', 'viernes')),
    CONSTRAINT ck_ejercicio_orden CHECK (orden BETWEEN 0 AND 20)
);

CREATE TABLE ejercicio_sustitucion (
    id            BIGINT GENERATED ALWAYS AS IDENTITY,
    ejercicio_id  BIGINT       NOT NULL,
    sustitucion   VARCHAR(300) NOT NULL,
    CONSTRAINT pk_ejercicio_sustitucion PRIMARY KEY (id),
    CONSTRAINT fk_ejercicio_sustitucion_ejercicio FOREIGN KEY (ejercicio_id) REFERENCES ejercicio (id) ON DELETE CASCADE
);

CREATE TABLE sesion_entreno (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20) NOT NULL,
    fecha           DATE        NOT NULL,
    dia_id          VARCHAR(10),
    hecho           BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_sesion_entreno PRIMARY KEY (id),
    CONSTRAINT uq_sesion_entreno_usuario_fecha UNIQUE (codigo_usuario, fecha),
    CONSTRAINT fk_sesion_entreno_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_sesion_entreno_dia CHECK (dia_id IN ('lunes', 'martes', 'miercoles', 'jueves', 'viernes'))
);

CREATE TABLE registro_serie (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    sesion_id        BIGINT       NOT NULL,
    clave_ejercicio  VARCHAR(40)  NOT NULL,
    serie            INTEGER      NOT NULL,
    kg               NUMERIC(6,2),
    reps             INTEGER,
    CONSTRAINT pk_registro_serie PRIMARY KEY (id),
    CONSTRAINT fk_registro_serie_sesion FOREIGN KEY (sesion_id) REFERENCES sesion_entreno (id) ON DELETE CASCADE,
    CONSTRAINT fk_registro_serie_ejercicio FOREIGN KEY (clave_ejercicio) REFERENCES ejercicio (clave_ejercicio),
    CONSTRAINT ck_registro_serie_serie CHECK (serie BETWEEN 1 AND 20),
    CONSTRAINT ck_registro_serie_kg CHECK (kg IS NULL OR kg BETWEEN 0 AND 500),
    CONSTRAINT ck_registro_serie_reps CHECK (reps IS NULL OR reps BETWEEN 0 AND 100)
);

CREATE TABLE plan_dia (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20) NOT NULL,
    fecha           DATE        NOT NULL,
    dia_id          VARCHAR(10) NOT NULL,
    CONSTRAINT pk_plan_dia PRIMARY KEY (id),
    CONSTRAINT uq_plan_dia_usuario_fecha UNIQUE (codigo_usuario, fecha),
    CONSTRAINT fk_plan_dia_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_plan_dia_dia CHECK (dia_id IN ('lunes', 'martes', 'miercoles', 'jueves', 'viernes'))
);

-- ---------------------------------------------------------------------
-- 5. Progreso y agua
-- ---------------------------------------------------------------------
CREATE TABLE registro_peso (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20)  NOT NULL,
    fecha           DATE         NOT NULL,
    kg              NUMERIC(5,1) NOT NULL,
    CONSTRAINT pk_registro_peso PRIMARY KEY (id),
    CONSTRAINT uq_registro_peso_usuario_fecha UNIQUE (codigo_usuario, fecha),
    CONSTRAINT fk_registro_peso_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_registro_peso_kg CHECK (kg BETWEEN 20 AND 400)
);

CREATE TABLE registro_agua (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20) NOT NULL,
    fecha           DATE        NOT NULL,
    ml              INTEGER     NOT NULL,
    hora            VARCHAR(5),
    CONSTRAINT pk_registro_agua PRIMARY KEY (id),
    CONSTRAINT fk_registro_agua_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_registro_agua_ml CHECK (ml BETWEEN 1 AND 5000),
    CONSTRAINT ck_registro_agua_hora CHECK (hora IS NULL OR hora ~ '^([01][0-9]|2[0-3]):[0-5][0-9]$')
);
CREATE INDEX idx_registro_agua_usuario_fecha ON registro_agua (codigo_usuario, fecha);

-- ---------------------------------------------------------------------
-- 6. Notificaciones
-- ---------------------------------------------------------------------
CREATE TABLE suscripcion_push (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20)   NOT NULL,
    endpoint        VARCHAR(1000) NOT NULL,
    p256dh          VARCHAR(500),
    auth            VARCHAR(500),
    CONSTRAINT pk_suscripcion_push PRIMARY KEY (id),
    CONSTRAINT uq_suscripcion_push_endpoint UNIQUE (endpoint),
    CONSTRAINT fk_suscripcion_push_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_suscripcion_push_endpoint CHECK (endpoint ~ '^https://')
);

CREATE TABLE configuracion_notificacion (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo_usuario  VARCHAR(20) NOT NULL,
    configuracion   TEXT        NOT NULL,
    CONSTRAINT pk_configuracion_notificacion PRIMARY KEY (id),
    CONSTRAINT uq_configuracion_notificacion_usuario UNIQUE (codigo_usuario),
    CONSTRAINT fk_configuracion_notificacion_usuario FOREIGN KEY (codigo_usuario) REFERENCES usuario_app (codigo_usuario) ON DELETE CASCADE
);

-- =====================================================================
-- SEMILLA
-- =====================================================================

-- Usuarios de demostración. Los hashes son de contraseñas aleatorias que no se guardan:
-- el servidor reemplaza el del administrador con ADMIN_CONTRASENA (archivo .env) al arrancar.
INSERT INTO usuario_app (usuario, hash_contrasena, codigo_usuario, nombre, cedula, rol) VALUES
  ('juan', '120000:5n+H+ZyJHonK4FMuBqKg1w==:/d/NN380ijCW7tI+SxtZJX6qLuTYnkXn2Cblt2yLKyc=', 'USR-0001', 'Juan', '1711111110', 'ADMIN'),
  ('ana.torres', '120000:7rP6rXPGF1pK+Av7vTFNUA==:2fm57GodcaNK/8p6HQV0RcTOY3y0zxMLc7cOD+eup6I=', 'USR-0002', 'Ana Torres', '0912345675', 'USUARIO'),
  ('carlos.vera', '120000:Fgt/HtK9JdLToZVlvQQoxw==:fAxAMmJt8Q12A6cHWzK1A8yxyutlEZjXj6kkmtF9IBQ=', 'USR-0003', 'Carlos Vera', '0102030400', 'USUARIO'),
  ('lucia.mena', '120000:nBp0ltRUIz1Z6FWkTBQcWg==:bOlwAi12Z6tajwW1bGr78L3sq/4Q3TmetvEs1KIO8z4=', 'USR-0004', 'Lucía Mena', '3012345678', 'USUARIO'),
  ('diego.paz', '120000:btO1HEeoERpXxQf9LuGu4Q==:JFgQFhQeOd1Ux07EV7DQYTD22e26MaDjK0UjaxpBvEc=', 'USR-0005', 'Diego Paz', '1300000013', 'USUARIO');

INSERT INTO perfil (codigo_usuario, nombre, sexo, actividad, edad, altura_cm, peso_kg, meta_kg, meta_agua_ml, confirmado) VALUES
  ('USR-0001', 'Juan', 'h', 'moderada', 19, 185, 87, 75, 2500, true),
  ('USR-0002', 'Ana Torres', 'm', 'ligera', 24, 162, 61.5, 58, 2200, true),
  ('USR-0003', 'Carlos Vera', 'h', 'alta', 31, 176, 79, 74, 3000, true),
  ('USR-0004', 'Lucía Mena', 'm', 'moderada', 28, 158, 55, 55, 2000, false),
  ('USR-0005', 'Diego Paz', 'h', 'sedentaria', 42, 170, 92.5, 82, 2500, false);

INSERT INTO categoria_alimento (codigo, nombre) VALUES
  ('PRO', 'Proteína'),
  ('CAR', 'Carbohidrato'),
  ('LEG', 'Legumbre'),
  ('FRU', 'Fruta'),
  ('VER', 'Verdura'),
  ('GRA', 'Grasa'),
  ('LAC', 'Lácteo'),
  ('EXT', 'Extra');

-- Valores por 100 g, referencia tipo USDA FoodData Central. Precio referencial en USD por kilo.
INSERT INTO alimento (codigo, nombre, categoria_id, kcal, proteina, carbohidratos, grasa, precio_referencial, origen) VALUES
  ('ALI-001', 'Pechuga de pollo (cocida)', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 165, 31, 0, 3.6, 6.50, 'VITA'),
  ('ALI-002', 'Huevo', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 143, 12.6, 0.7, 9.5, 6.50, 'VITA'),
  ('ALI-003', 'Carne de res magra (cocida)', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 217, 26, 0, 12, 6.50, 'VITA'),
  ('ALI-004', 'Atún en agua (escurrido)', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 116, 26, 0, 1, 6.50, 'VITA'),
  ('ALI-005', 'Tilapia / pescado blanco', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 128, 26, 0, 2.7, 6.50, 'VITA'),
  ('ALI-006', 'Camarón (cocido)', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 99, 24, 0.2, 0.3, 6.50, 'VITA'),
  ('ALI-007', 'Queso fresco', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 264, 17, 3, 20, 6.50, 'VITA'),
  ('ALI-008', 'Yogur griego natural', (SELECT id FROM categoria_alimento WHERE codigo = 'PRO'), 59, 10, 3.6, 0.4, 6.50, 'VITA'),
  ('ALI-009', 'Leche semidescremada', (SELECT id FROM categoria_alimento WHERE codigo = 'LAC'), 50, 3.4, 4.9, 1.9, 3.20, 'VITA'),
  ('ALI-010', 'Arroz blanco cocido', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 130, 2.7, 28, 0.3, 1.80, 'VITA'),
  ('ALI-011', 'Papa cocida', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 87, 1.9, 20, 0.1, 1.80, 'VITA'),
  ('ALI-012', 'Plátano verde (cocido)', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 116, 0.8, 31, 0.2, 1.80, 'VITA'),
  ('ALI-013', 'Yuca cocida', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 160, 1.4, 38, 0.3, 1.80, 'VITA'),
  ('ALI-014', 'Pan integral', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 247, 13, 41, 3.4, 1.80, 'VITA'),
  ('ALI-015', 'Avena en hojuelas (seca)', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 389, 17, 66, 7, 1.80, 'VITA'),
  ('ALI-016', 'Lenteja cocida', (SELECT id FROM categoria_alimento WHERE codigo = 'LEG'), 116, 9, 20, 0.4, 2.20, 'VITA'),
  ('ALI-017', 'Fréjol cocido', (SELECT id FROM categoria_alimento WHERE codigo = 'LEG'), 127, 9, 23, 0.5, 2.20, 'VITA'),
  ('ALI-018', 'Quinua cocida', (SELECT id FROM categoria_alimento WHERE codigo = 'CAR'), 120, 4.4, 21, 1.9, 1.80, 'VITA'),
  ('ALI-019', 'Banano / guineo', (SELECT id FROM categoria_alimento WHERE codigo = 'FRU'), 89, 1.1, 23, 0.3, 1.50, 'VITA'),
  ('ALI-020', 'Manzana', (SELECT id FROM categoria_alimento WHERE codigo = 'FRU'), 52, 0.3, 14, 0.2, 1.50, 'VITA'),
  ('ALI-021', 'Papaya', (SELECT id FROM categoria_alimento WHERE codigo = 'FRU'), 43, 0.5, 11, 0.3, 1.50, 'VITA'),
  ('ALI-022', 'Aguacate', (SELECT id FROM categoria_alimento WHERE codigo = 'GRA'), 160, 2, 9, 15, 7.00, 'VITA'),
  ('ALI-023', 'Ensalada de hojas y tomate', (SELECT id FROM categoria_alimento WHERE codigo = 'VER'), 20, 1, 4, 0.2, 2.00, 'VITA'),
  ('ALI-024', 'Brócoli cocido', (SELECT id FROM categoria_alimento WHERE codigo = 'VER'), 35, 2.4, 7, 0.4, 2.00, 'VITA'),
  ('ALI-025', 'Aceite (oliva/girasol)', (SELECT id FROM categoria_alimento WHERE codigo = 'GRA'), 884, 0, 0, 100, 7.00, 'VITA'),
  ('ALI-026', 'Maní', (SELECT id FROM categoria_alimento WHERE codigo = 'GRA'), 567, 26, 16, 49, 7.00, 'VITA'),
  ('ALI-027', 'Mantequilla de maní', (SELECT id FROM categoria_alimento WHERE codigo = 'GRA'), 588, 25, 20, 50, 7.00, 'VITA'),
  ('ALI-028', 'Mayonesa', (SELECT id FROM categoria_alimento WHERE codigo = 'GRA'), 680, 1, 1, 75, 7.00, 'NUTRIRED'),
  ('ALI-029', 'Azúcar', (SELECT id FROM categoria_alimento WHERE codigo = 'EXT'), 387, 0, 100, 0, 1.20, 'NUTRIRED');

INSERT INTO receta (nombre, porciones) VALUES
  ('Pollo con arroz y ensalada', 1),
  ('Encebollado (versión ligera)', 1),
  ('Bolón de verde con huevo', 1),
  ('Avena con fruta y maní', 1),
  ('Menestra de lenteja con pollo y arroz', 1);

INSERT INTO receta_ingrediente (receta_id, alimento_id, nombre, gramos, nota) VALUES
  ((SELECT id FROM receta WHERE nombre = 'Pollo con arroz y ensalada'), (SELECT id FROM alimento WHERE codigo = 'ALI-001'), 'Pechuga de pollo (cocida)', 150, '1 porción'),
  ((SELECT id FROM receta WHERE nombre = 'Pollo con arroz y ensalada'), (SELECT id FROM alimento WHERE codigo = 'ALI-010'), 'Arroz blanco cocido', 160, '1 taza'),
  ((SELECT id FROM receta WHERE nombre = 'Pollo con arroz y ensalada'), (SELECT id FROM alimento WHERE codigo = 'ALI-023'), 'Ensalada de hojas y tomate', 150, '1 plato'),
  ((SELECT id FROM receta WHERE nombre = 'Pollo con arroz y ensalada'), (SELECT id FROM alimento WHERE codigo = 'ALI-022'), 'Aguacate', 50, '1/3 unidad'),
  ((SELECT id FROM receta WHERE nombre = 'Pollo con arroz y ensalada'), (SELECT id FROM alimento WHERE codigo = 'ALI-025'), 'Aceite (oliva/girasol)', 7, '1/2 cucharada'),
  ((SELECT id FROM receta WHERE nombre = 'Encebollado (versión ligera)'), (SELECT id FROM alimento WHERE codigo = 'ALI-005'), 'Tilapia / pescado blanco', 150, 'pescado'),
  ((SELECT id FROM receta WHERE nombre = 'Encebollado (versión ligera)'), (SELECT id FROM alimento WHERE codigo = 'ALI-013'), 'Yuca cocida', 100, '1 trozo'),
  ((SELECT id FROM receta WHERE nombre = 'Encebollado (versión ligera)'), (SELECT id FROM alimento WHERE codigo = 'ALI-023'), 'Ensalada de hojas y tomate', 100, 'cebolla y tomate'),
  ((SELECT id FROM receta WHERE nombre = 'Encebollado (versión ligera)'), (SELECT id FROM alimento WHERE codigo = 'ALI-025'), 'Aceite (oliva/girasol)', 5, '1 cucharadita'),
  ((SELECT id FROM receta WHERE nombre = 'Bolón de verde con huevo'), (SELECT id FROM alimento WHERE codigo = 'ALI-012'), 'Plátano verde (cocido)', 180, '1,5 unidades'),
  ((SELECT id FROM receta WHERE nombre = 'Bolón de verde con huevo'), (SELECT id FROM alimento WHERE codigo = 'ALI-002'), 'Huevo', 100, '2 unidades'),
  ((SELECT id FROM receta WHERE nombre = 'Bolón de verde con huevo'), (SELECT id FROM alimento WHERE codigo = 'ALI-007'), 'Queso fresco', 30, 'poco queso'),
  ((SELECT id FROM receta WHERE nombre = 'Bolón de verde con huevo'), (SELECT id FROM alimento WHERE codigo = 'ALI-025'), 'Aceite (oliva/girasol)', 7, '1/2 cucharada'),
  ((SELECT id FROM receta WHERE nombre = 'Avena con fruta y maní'), (SELECT id FROM alimento WHERE codigo = 'ALI-015'), 'Avena en hojuelas (seca)', 40, '1/2 taza'),
  ((SELECT id FROM receta WHERE nombre = 'Avena con fruta y maní'), (SELECT id FROM alimento WHERE codigo = 'ALI-009'), 'Leche semidescremada', 240, '1 vaso'),
  ((SELECT id FROM receta WHERE nombre = 'Avena con fruta y maní'), (SELECT id FROM alimento WHERE codigo = 'ALI-019'), 'Banano / guineo', 120, '1 unidad'),
  ((SELECT id FROM receta WHERE nombre = 'Avena con fruta y maní'), (SELECT id FROM alimento WHERE codigo = 'ALI-026'), 'Maní', 15, '1/2 puñado'),
  ((SELECT id FROM receta WHERE nombre = 'Menestra de lenteja con pollo y arroz'), (SELECT id FROM alimento WHERE codigo = 'ALI-016'), 'Lenteja cocida', 200, '1 taza'),
  ((SELECT id FROM receta WHERE nombre = 'Menestra de lenteja con pollo y arroz'), (SELECT id FROM alimento WHERE codigo = 'ALI-001'), 'Pechuga de pollo (cocida)', 150, '1 porción'),
  ((SELECT id FROM receta WHERE nombre = 'Menestra de lenteja con pollo y arroz'), (SELECT id FROM alimento WHERE codigo = 'ALI-010'), 'Arroz blanco cocido', 120, '3/4 taza'),
  ((SELECT id FROM receta WHERE nombre = 'Menestra de lenteja con pollo y arroz'), (SELECT id FROM alimento WHERE codigo = 'ALI-025'), 'Aceite (oliva/girasol)', 7, '1/2 cucharada');

INSERT INTO ranura_comida (codigo_usuario, clave_ranura, nombre, hora, orden) VALUES
  ('USR-0001', 'c1', 'Desayuno', '07:00', 0),
  ('USR-0001', 'c2', 'Media mañana', '10:00', 1),
  ('USR-0001', 'c3', 'Almuerzo', '13:00', 2),
  ('USR-0001', 'c4', 'Media tarde', '16:30', 3),
  ('USR-0001', 'c5', 'Cena', '20:00', 4),
  ('USR-0002', 'c1', 'Desayuno', '07:00', 0),
  ('USR-0002', 'c2', 'Media mañana', '10:00', 1),
  ('USR-0002', 'c3', 'Almuerzo', '13:00', 2),
  ('USR-0002', 'c4', 'Media tarde', '16:30', 3),
  ('USR-0002', 'c5', 'Cena', '20:00', 4),
  ('USR-0003', 'c1', 'Desayuno', '07:00', 0),
  ('USR-0003', 'c2', 'Media mañana', '10:00', 1),
  ('USR-0003', 'c3', 'Almuerzo', '13:00', 2),
  ('USR-0003', 'c4', 'Media tarde', '16:30', 3),
  ('USR-0003', 'c5', 'Cena', '20:00', 4),
  ('USR-0004', 'c1', 'Desayuno', '07:00', 0),
  ('USR-0004', 'c2', 'Media mañana', '10:00', 1),
  ('USR-0004', 'c3', 'Almuerzo', '13:00', 2),
  ('USR-0004', 'c4', 'Media tarde', '16:30', 3),
  ('USR-0004', 'c5', 'Cena', '20:00', 4),
  ('USR-0005', 'c1', 'Desayuno', '07:00', 0),
  ('USR-0005', 'c2', 'Media mañana', '10:00', 1),
  ('USR-0005', 'c3', 'Almuerzo', '13:00', 2),
  ('USR-0005', 'c4', 'Media tarde', '16:30', 3),
  ('USR-0005', 'c5', 'Cena', '20:00', 4);

-- Comidas: el número indica hace cuántos días se registró.
INSERT INTO registro_comida (codigo_usuario, fecha, clave_ranura, nombre, kcal, proteina, carbohidratos, grasa, estimado, hora) VALUES
  ('USR-0001', CURRENT_DATE - 1, 'c1', 'Desayuno', 412, 18.6, 58, 12.1, FALSE, '07:10'),
  ('USR-0001', CURRENT_DATE - 1, 'c3', 'Almuerzo', 627, 53.3, 55.3, 20.7, FALSE, '13:05'),
  ('USR-0001', CURRENT_DATE - 0, 'c1', 'Desayuno', 380, 22, 41, 13.5, FALSE, '07:05'),
  ('USR-0002', CURRENT_DATE - 0, 'c3', 'Almuerzo', 540, 41, 48, 18, FALSE, '12:40'),
  ('USR-0003', CURRENT_DATE - 0, 'c2', 'Media mañana', 210, 10, 24, 9, FALSE, '10:15'),
  ('USR-0004', CURRENT_DATE - 2, 'c5', 'Cena', 450, 35, 30, 18, FALSE, '20:10');

INSERT INTO registro_comida_item (registro_comida_id, nombre, gramos) VALUES
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c1' AND hora = '07:10'), 'Avena en hojuelas (seca)', 40),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c1' AND hora = '07:10'), 'Leche semidescremada', 240),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c1' AND hora = '07:10'), 'Banano / guineo', 120),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c3' AND hora = '13:05'), 'Pechuga de pollo (cocida)', 150),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c3' AND hora = '13:05'), 'Arroz blanco cocido', 160),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 1 AND clave_ranura = 'c3' AND hora = '13:05'), 'Aguacate', 50),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c1' AND hora = '07:05'), 'Huevo', 100),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c1' AND hora = '07:05'), 'Pan integral', 60),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0002' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c3' AND hora = '12:40'), 'Tilapia / pescado blanco', 150),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0002' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c3' AND hora = '12:40'), 'Yuca cocida', 120),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0003' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c2' AND hora = '10:15'), 'Yogur griego natural', 200),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0003' AND fecha = CURRENT_DATE - 0 AND clave_ranura = 'c2' AND hora = '10:15'), 'Maní', 15),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0004' AND fecha = CURRENT_DATE - 2 AND clave_ranura = 'c5' AND hora = '20:10'), 'Huevo', 100),
  ((SELECT id FROM registro_comida WHERE codigo_usuario = 'USR-0004' AND fecha = CURRENT_DATE - 2 AND clave_ranura = 'c5' AND hora = '20:10'), 'Brócoli cocido', 150);

INSERT INTO ejercicio (dia_id, clave_ejercicio, orden, nombre, grupo, tecnica, series, reps, descanso, casa) VALUES
  ('jueves', 'peso-muerto-rumano', 0, 'Peso muerto rumano', 'Isquios, glúteo', 'Rodillas poco flexionadas, lleva la cadera atrás bajando la barra pegada a las piernas. Espalda neutra, sube apretando glúteo.', '4', '8–10', '90–120 s', 'Con barra o mancuernas; prioriza la técnica.'),
  ('jueves', 'hip-thrust', 1, 'Hip thrust', 'Glúteo', 'Espalda alta apoyada en banco, barra sobre la cadera, empuja hasta alinear tronco y muslos, pausa arriba.', '4', '8–12', '90 s', 'Puente de glúteo con mancuerna, apoyado en banco o sofá firme.'),
  ('jueves', 'prensa-j', 2, 'Prensa', 'Cuádriceps, glúteo', 'Pies un poco más altos en la plataforma para implicar glúteo. Baja controlado.', '3', '10–12', '75–90 s', 'Sentadilla goblet o búlgara con mancuernas.'),
  ('jueves', 'pantorrillas-j', 3, 'Pantorrillas', 'Gemelos', 'Rango completo, pausa arriba 1 s, bajada lenta.', '4', '12–20', '45–60 s', 'De pie con mancuerna sobre un escalón.'),
  ('lunes', 'prensa', 0, 'Prensa o sentadilla', 'Cuádriceps, glúteo', 'Pies al ancho de hombros, baja controlando hasta ~90°, empuja con todo el pie sin bloquear de golpe la rodilla. Espalda apoyada y abdomen firme.', '4', '8–12', '90–120 s', 'Sentadilla goblet con mancuerna o sentadilla con barra.'),
  ('lunes', 'zancada', 1, 'Zancada', 'Cuádriceps, glúteo', 'Paso largo, baja la rodilla de atrás hacia el suelo sin tocarlo, tronco erguido. Alterna piernas.', '3', '10–12 por pierna', '60–90 s', 'Zancadas con mancuernas o con barra.'),
  ('lunes', 'curl-femoral', 2, 'Curl femoral', 'Isquios', 'Flexiona la rodilla llevando el talón al glúteo sin despegar la cadera. Baja lento.', '3', '10–15', '60 s', 'Peso muerto rumano ligero con barra o mancuernas.'),
  ('lunes', 'pantorrillas', 3, 'Pantorrillas', 'Gemelos', 'Sube a la punta del pie al máximo, pausa 1 s arriba, baja lento buscando estiramiento.', '4', '12–20', '45–60 s', 'De pie con mancuerna sobre un escalón.'),
  ('martes', 'press-banca', 0, 'Press de banca', 'Pecho, tríceps', 'Escápulas juntas y apoyadas, baja la barra al pecho medio, codos ~45°, empuja sin rebotar.', '4', '6–10', '90–120 s', 'Press con mancuernas en banco o suelo; flexiones si falta banco.'),
  ('martes', 'remo', 1, 'Remo', 'Espalda, bíceps', 'Tronco inclinado ~45°, espalda neutra, lleva el codo atrás apretando la escápula.', '4', '8–12', '90 s', 'Remo con mancuernas apoyado en banco o remo con barra.'),
  ('martes', 'jalon-pecho', 2, 'Jalón al pecho', 'Dorsal', 'Agarre algo más ancho que los hombros, lleva la barra al pecho alto bajando los omóplatos.', '3', '10–12', '75 s', 'Usa tu jalón; si no, dominadas asistidas con banda.'),
  ('martes', 'elevaciones-laterales', 3, 'Elevaciones laterales', 'Hombro medio', 'Sube los brazos a los lados hasta la altura del hombro, codos algo flexionados, sin impulso.', '3', '12–15', '45–60 s', 'Con mancuernas; si pesan, más reps con menos peso.'),
  ('miercoles', 'bici', 0, 'Bicicleta o elíptica', 'Cardio', '20–30 min a intensidad moderada: deberías poder hablar con frases cortas. Opcional: intervalos 1 min fuerte / 2 min suave.', '1', '20–30 min', '—', 'Tu bicicleta, ritmo moderado constante.'),
  ('miercoles', 'movilidad', 1, 'Movilidad', 'Cadera, columna, hombro', 'Cadera 90/90, gato-camello, rotaciones de hombro y tobillo. Movimientos lentos y controlados.', '1', '8–10 min', '—', 'Sin equipo, en el piso.'),
  ('miercoles', 'plancha', 2, 'Plancha', 'Core', 'Antebrazos y punta de pies, cuerpo recto, glúteos y abdomen apretados. No hundas la cadera.', '3', '30–45 s', '45 s', 'Sin equipo.'),
  ('miercoles', 'dead-bug', 3, 'Dead bug', 'Core profundo', 'Boca arriba, baja brazo y pierna contrarios sin arquear la zona lumbar. Vuelve y alterna.', '3', '8–10 por lado', '45 s', 'Sin equipo.'),
  ('viernes', 'press-hombros', 0, 'Press de hombros', 'Hombro, tríceps', 'Sentado o de pie, abdomen firme, empuja arriba sin arquear la espalda. Baja con control.', '4', '6–10', '90 s', 'Press de pie con mancuernas o barra.'),
  ('viernes', 'dominadas', 1, 'Dominadas asistidas o jalón', 'Dorsal, bíceps', 'Agarre prono. Si asistidas, usa banda o máquina; baja los omóplatos y lleva el pecho a la barra.', '4', '6–10', '90 s', 'Tu jalón o dominadas asistidas con banda.'),
  ('viernes', 'press-inclinado', 2, 'Press inclinado', 'Pecho superior', 'Banco a 30°, baja al pecho alto, codos ~45°, empuja sin rebote.', '3', '8–12', '75–90 s', 'Mancuernas en banco inclinado o flexiones con pies elevados.'),
  ('viernes', 'remo-v', 3, 'Remo', 'Espalda media', 'Tira el codo atrás apretando la escápula, tronco estable. Controla la bajada.', '3', '10–12', '75 s', 'Remo con mancuernas apoyado en banco.');

INSERT INTO ejercicio_sustitucion (ejercicio_id, sustitucion) VALUES
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'peso-muerto-rumano'), 'Buenos días con barra'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'peso-muerto-rumano'), 'RDL con mancuernas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'peso-muerto-rumano'), 'Peso muerto con kettlebell'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'hip-thrust'), 'Puente de glúteo'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'hip-thrust'), 'Hip thrust a una pierna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'hip-thrust'), 'Patada en polea'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa-j'), 'Sentadilla goblet'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa-j'), 'Sentadilla hack'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa-j'), 'Step-up'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas-j'), 'Sentado'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas-j'), 'A una pierna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas-j'), 'En prensa'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa'), 'Sentadilla goblet'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa'), 'Sentadilla búlgara'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'prensa'), 'Prensa a una pierna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'zancada'), 'Zancada caminando'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'zancada'), 'Step-up a banco'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'zancada'), 'Sentadilla búlgara'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'curl-femoral'), 'Curl femoral sentado'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'curl-femoral'), 'Peso muerto rumano'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'curl-femoral'), 'Curl con mancuerna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas'), 'Pantorrilla sentado'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas'), 'A una pierna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'pantorrillas'), 'En prensa'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-banca'), 'Press con mancuernas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-banca'), 'Press inclinado'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-banca'), 'Flexiones con peso'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo'), 'Remo con mancuerna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo'), 'Remo en máquina'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo'), 'Remo con barra T'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'jalon-pecho'), 'Dominadas asistidas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'jalon-pecho'), 'Jalón agarre neutro'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'jalon-pecho'), 'Pullover'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'elevaciones-laterales'), 'Elevación en polea'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'elevaciones-laterales'), 'Lateral inclinado'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'elevaciones-laterales'), 'Press Arnold ligero'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'bici'), 'Trote continuo'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'bici'), 'Caminata en pendiente'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'bici'), 'Remo cardio'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'movilidad'), 'Movilidad de cadera'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'movilidad'), 'Estiramiento dinámico'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'movilidad'), 'Yoga suave'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'plancha'), 'Plancha con rodillas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'plancha'), 'Plancha lateral'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'plancha'), 'Rueda abdominal'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dead-bug'), 'Bird dog'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dead-bug'), 'Hollow hold'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dead-bug'), 'Elevación de piernas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-hombros'), 'Press con mancuernas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-hombros'), 'Press Arnold'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-hombros'), 'Press en máquina'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dominadas'), 'Jalón al pecho'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dominadas'), 'Dominada negativa'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'dominadas'), 'Remo invertido'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-inclinado'), 'Press inclinado con mancuernas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-inclinado'), 'Flexiones pies elevados'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'press-inclinado'), 'Aperturas inclinadas'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo-v'), 'Remo con mancuerna'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo-v'), 'Remo en polea'),
  ((SELECT id FROM ejercicio WHERE clave_ejercicio = 'remo-v'), 'Face pull');

INSERT INTO sesion_entreno (codigo_usuario, fecha, dia_id, hecho) VALUES
  ('USR-0001', CURRENT_DATE - 7, 'lunes', true),
  ('USR-0001', CURRENT_DATE - 6, 'martes', true),
  ('USR-0001', CURRENT_DATE - 5, 'miercoles', true),
  ('USR-0001', CURRENT_DATE - 4, 'jueves', false),
  ('USR-0002', CURRENT_DATE - 3, 'lunes', true),
  ('USR-0003', CURRENT_DATE - 2, 'martes', true);

INSERT INTO registro_serie (sesion_id, clave_ejercicio, serie, kg, reps) VALUES
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 7), 'prensa', 1, 80, 12),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 7), 'prensa', 2, 90, 10),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 7), 'zancada', 1, 16, 12),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 6), 'press-banca', 1, 50, 10),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 6), 'press-banca', 2, 55, 8),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0001' AND fecha = CURRENT_DATE - 6), 'remo', 1, 40, 12),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0002' AND fecha = CURRENT_DATE - 3), 'prensa', 1, 60, 12),
  ((SELECT id FROM sesion_entreno WHERE codigo_usuario = 'USR-0003' AND fecha = CURRENT_DATE - 2), 'press-banca', 1, 70, 8);

-- Reasignaciones de rutina (función "mover entreno")
INSERT INTO plan_dia (codigo_usuario, fecha, dia_id) VALUES
  ('USR-0001', CURRENT_DATE - 10, 'viernes'),
  ('USR-0002', CURRENT_DATE - 9, 'martes'),
  ('USR-0003', CURRENT_DATE - 8, 'lunes'),
  ('USR-0004', CURRENT_DATE - 7, 'jueves'),
  ('USR-0005', CURRENT_DATE - 6, 'miercoles');

INSERT INTO registro_peso (codigo_usuario, fecha, kg) VALUES
  ('USR-0001', CURRENT_DATE - 28, 89.5),
  ('USR-0001', CURRENT_DATE - 21, 88.8),
  ('USR-0001', CURRENT_DATE - 14, 88.1),
  ('USR-0001', CURRENT_DATE - 7, 87.4),
  ('USR-0001', CURRENT_DATE - 0, 87),
  ('USR-0002', CURRENT_DATE - 7, 61.5),
  ('USR-0003', CURRENT_DATE - 7, 79),
  ('USR-0005', CURRENT_DATE - 3, 92.5);

INSERT INTO registro_agua (codigo_usuario, fecha, ml, hora) VALUES
  ('USR-0001', CURRENT_DATE - 0, 250, '07:30'),
  ('USR-0001', CURRENT_DATE - 0, 500, '10:15'),
  ('USR-0001', CURRENT_DATE - 1, 500, '09:00'),
  ('USR-0001', CURRENT_DATE - 1, 750, '15:00'),
  ('USR-0002', CURRENT_DATE - 0, 250, '08:00'),
  ('USR-0003', CURRENT_DATE - 0, 500, '11:00'),
  ('USR-0004', CURRENT_DATE - 1, 250, '18:00');

-- Suscripciones de ejemplo (direcciones ficticias; no reciben avisos porque las configuraciones están inactivas)
INSERT INTO suscripcion_push (codigo_usuario, endpoint, p256dh, auth) VALUES
  ('USR-0001', 'https://push.ejemplo.invalid/suscripcion/1', 'clave-de-ejemplo-1', 'auth-ejemplo-1'),
  ('USR-0002', 'https://push.ejemplo.invalid/suscripcion/2', 'clave-de-ejemplo-2', 'auth-ejemplo-2'),
  ('USR-0003', 'https://push.ejemplo.invalid/suscripcion/3', 'clave-de-ejemplo-3', 'auth-ejemplo-3'),
  ('USR-0004', 'https://push.ejemplo.invalid/suscripcion/4', 'clave-de-ejemplo-4', 'auth-ejemplo-4'),
  ('USR-0005', 'https://push.ejemplo.invalid/suscripcion/5', 'clave-de-ejemplo-5', 'auth-ejemplo-5');

INSERT INTO configuracion_notificacion (codigo_usuario, configuracion) VALUES
  ('USR-0001', '{"silencioIni":"22:30","silencioFin":"06:30","agua":{"activo":false,"modo":"intervalo","cadaMin":120,"franjaIni":"08:00","franjaFin":"20:00","horas":[],"metaFrena":true},"comidas":{"activo":false,"porComida":{}},"entreno":{"activo":false,"hora":"18:30","anticipacionMin":60},"progreso":{"activo":false,"dia":0,"hora":"09:00"}}'),
  ('USR-0002', '{"silencioIni":"22:30","silencioFin":"06:30","agua":{"activo":false,"modo":"intervalo","cadaMin":120,"franjaIni":"08:00","franjaFin":"20:00","horas":[],"metaFrena":true},"comidas":{"activo":false,"porComida":{}},"entreno":{"activo":false,"hora":"18:30","anticipacionMin":60},"progreso":{"activo":false,"dia":0,"hora":"09:00"}}'),
  ('USR-0003', '{"silencioIni":"22:30","silencioFin":"06:30","agua":{"activo":false,"modo":"intervalo","cadaMin":120,"franjaIni":"08:00","franjaFin":"20:00","horas":[],"metaFrena":true},"comidas":{"activo":false,"porComida":{}},"entreno":{"activo":false,"hora":"18:30","anticipacionMin":60},"progreso":{"activo":false,"dia":0,"hora":"09:00"}}'),
  ('USR-0004', '{"silencioIni":"22:30","silencioFin":"06:30","agua":{"activo":false,"modo":"intervalo","cadaMin":120,"franjaIni":"08:00","franjaFin":"20:00","horas":[],"metaFrena":true},"comidas":{"activo":false,"porComida":{}},"entreno":{"activo":false,"hora":"18:30","anticipacionMin":60},"progreso":{"activo":false,"dia":0,"hora":"09:00"}}'),
  ('USR-0005', '{"silencioIni":"22:30","silencioFin":"06:30","agua":{"activo":false,"modo":"intervalo","cadaMin":120,"franjaIni":"08:00","franjaFin":"20:00","horas":[],"metaFrena":true},"comidas":{"activo":false,"porComida":{}},"entreno":{"activo":false,"hora":"18:30","anticipacionMin":60},"progreso":{"activo":false,"dia":0,"hora":"09:00"}}');
