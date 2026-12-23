-- =====================================================================
-- Módulo CITAS (examen supletorio LP2) - Consultorio odontológico
-- Crea desde cero las 2 tablas del tema y su semilla (5 registros por tabla).
-- Correr:  psql -U vita -h localhost -d vitadb -f modulo-citas/bd.sql
-- Se puede correr varias veces: borra y vuelve a crear SOLO estas 2 tablas.
-- =====================================================================
SET client_encoding = 'UTF8';

-- Primero la tabla hija (tiene la FK) y después la tabla padre.
DROP TABLE IF EXISTS cita;
DROP TABLE IF EXISTS odontologo;

-- ---------------------------------------------------------------------
-- Tabla relacionada
-- ---------------------------------------------------------------------
CREATE TABLE odontologo (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre          VARCHAR(80)   NOT NULL,
    valor_consulta  NUMERIC(10,2) NOT NULL,
    CONSTRAINT pk_odontologo PRIMARY KEY (id),
    CONSTRAINT uq_odontologo_nombre UNIQUE (nombre),
    CONSTRAINT ck_odontologo_valor CHECK (valor_consulta > 0)
);

-- ---------------------------------------------------------------------
-- Tabla principal
-- ---------------------------------------------------------------------
CREATE TABLE cita (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    codigo           VARCHAR(8)  NOT NULL,
    paciente_nombre  VARCHAR(80) NOT NULL,
    cedula           VARCHAR(10) NOT NULL,
    fecha_hora       TIMESTAMP   NOT NULL,
    duracion_min     INTEGER     NOT NULL,
    estado           VARCHAR(10) NOT NULL,
    odontologo_id    BIGINT      NOT NULL,
    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT uq_cita_codigo UNIQUE (codigo),
    CONSTRAINT fk_cita_odontologo FOREIGN KEY (odontologo_id) REFERENCES odontologo (id),
    CONSTRAINT ck_cita_codigo CHECK (codigo ~ '^CIT-[0-9]{4}$'),
    CONSTRAINT ck_cita_cedula CHECK (cedula ~ '^[0-9]{10}$'),
    CONSTRAINT ck_cita_duracion CHECK (duracion_min BETWEEN 15 AND 120),
    CONSTRAINT ck_cita_estado CHECK (estado IN ('AGENDADA', 'ATENDIDA', 'CANCELADA'))
);

-- Última barrera de la regla de negocio: el índice único es PARCIAL (WHERE), así que
-- solo cuenta las AGENDADAS. Una cita CANCELADA o ATENDIDA no bloquea el horario.
CREATE UNIQUE INDEX uq_cita_odontologo_agenda
    ON cita (odontologo_id, fecha_hora)
    WHERE estado = 'AGENDADA';

-- ---------------------------------------------------------------------
-- Semilla
-- ---------------------------------------------------------------------
INSERT INTO odontologo (nombre, valor_consulta) VALUES
  ('Dra. Gabriela Salas', 25.00),
  ('Dr. Martín Cevallos', 30.00),
  ('Dra. Paola Endara',   35.50),
  ('Dr. Andrés Mora',     28.00),
  ('Dra. Lorena Vaca',    40.00);

-- El odontólogo se busca por nombre para no depender del id que genere la base.
INSERT INTO cita (codigo, paciente_nombre, cedula, fecha_hora, duracion_min, estado, odontologo_id) VALUES
  ('CIT-0001', 'María Fernanda López', '1712345675', '2027-02-15 09:00', 30, 'AGENDADA',
    (SELECT id FROM odontologo WHERE nombre = 'Dra. Gabriela Salas')),
  ('CIT-0002', 'José Luis Andrade',    '0912345675', '2027-02-15 10:00', 45, 'AGENDADA',
    (SELECT id FROM odontologo WHERE nombre = 'Dr. Martín Cevallos')),
  ('CIT-0003', 'Carla Muñoz',          '0102030400', '2026-12-10 11:30', 60, 'ATENDIDA',
    (SELECT id FROM odontologo WHERE nombre = 'Dra. Paola Endara')),
  ('CIT-0004', 'Pedro Quishpe',        '1300000013', '2027-02-16 15:00', 20, 'CANCELADA',
    (SELECT id FROM odontologo WHERE nombre = 'Dr. Andrés Mora')),
  ('CIT-0005', 'Sofía Benítez',        '1711111110', '2027-02-17 08:30', 90, 'AGENDADA',
    (SELECT id FROM odontologo WHERE nombre = 'Dra. Lorena Vaca'));
