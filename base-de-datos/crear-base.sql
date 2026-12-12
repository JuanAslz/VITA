-- =====================================================================
-- VITA - crear-base.sql
-- Crea el usuario y la base de datos de la aplicación.
-- Ejecutar UNA vez como superusuario:
--   psql -U postgres -f crear-base.sql
-- La contraseña del usuario 'vita' se cambia después con:
--   ALTER ROLE vita PASSWORD '...';   (y se pone la misma en servidor/.env)
-- =====================================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'vita') THEN
        CREATE ROLE vita WITH LOGIN PASSWORD 'cambiar-esta-clave';
    END IF;
END
$$;

SELECT 'CREATE DATABASE vitadb OWNER vita ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'vitadb')\gexec

GRANT ALL PRIVILEGES ON DATABASE vitadb TO vita;
