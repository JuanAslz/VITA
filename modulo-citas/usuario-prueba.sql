-- =====================================================================
-- Módulo CITAS - usuario de prueba con el rol que NO es administrador.
-- Sirve para demostrar el 403 al eliminar. Es una cuenta de prueba local.
-- Correr:  psql -U vita -h localhost -d vitadb -f modulo-citas/usuario-prueba.sql
--   usuario: recepcion     contraseña: Recepcion2027     rol: USUARIO
-- La contraseña se guarda como hash PBKDF2 (iteraciones:sal:hash), igual que en la base.
-- =====================================================================
SET client_encoding = 'UTF8';

INSERT INTO usuario_app (usuario, hash_contrasena, codigo_usuario, nombre, cedula, rol)
VALUES ('recepcion', '120000:PxZ7p+OND7t1ubbLTrm/og==:0cO8HS7f1/srdJ/SKm5em2HAD5uCzW6rRjd84ybFaRw=', 'USR-CITA', 'Recepción', '1712345006', 'USUARIO')
ON CONFLICT (usuario) DO NOTHING;
