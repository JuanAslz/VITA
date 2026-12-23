# Módulo de citas · Consultorio odontológico

Examen supletorio de Lenguajes de Programación II · Tema 1 · Juan Alejandro Arequipa Salazar

Módulo nuevo sobre el proyecto base VITA. Un consultorio agenda citas de pacientes con sus odontólogos.
**Regla de negocio:** un odontólogo no puede tener dos citas `AGENDADA` en la misma fecha y hora (409).

## Cómo probarlo

Requisitos: el proyecto base configurado como indica el [README principal](../README.md) (base `vitadb` y `servidor/.env`).

1. Crear las tablas y el usuario de prueba, desde la raíz del repositorio:

   ```powershell
   psql -U vita -h localhost -d vitadb -f modulo-citas/bd.sql
   psql -U vita -h localhost -d vitadb -f modulo-citas/usuario-prueba.sql
   ```

2. Levantar el back (REST en el puerto 8080 y SOAP en el 8081):

   ```powershell
   cd servidor; mvn spring-boot:run
   ```

3. Levantar el front en otra terminal y abrir <http://localhost:5180/citas>:

   ```powershell
   cd interfaz; npm install; npm run dev
   ```

## Usuarios de prueba

| Rol | Usuario | Contraseña | Puede |
|---|---|---|---|
| `ADMIN` | `juan` | la de `ADMIN_CONTRASENA` en `servidor/.env` | Todo, incluido eliminar |
| `USUARIO` | `recepcion` | `Recepcion2027` | Listar, consultar, crear y editar. Eliminar responde 403 |

## API REST

Todas las rutas piden `Authorization: Bearer <token>`; sin él responden 401.

| Método | Ruta | Respuestas |
|---|---|---|
| GET | `/api/v1/citas` | 200 |
| GET | `/api/v1/citas/{id}` | 200 · 404 |
| POST | `/api/v1/citas` | 201 + `Location` · 400 · 409 |
| PUT | `/api/v1/citas/{id}` | 200 · 400 · 404 · 409 |
| DELETE | `/api/v1/citas/{id}` | 204 · 403 · 404 |
| GET | `/api/v1/odontologos` | 200 (llena el select) |

## SOAP

- WSDL: <http://localhost:8081/soap/citas?wsdl>
- Operación: `consultarCitaPorCodigo(codigo)`. Llama al mismo `ServicioCita` que usa REST.
- `CIT-0001` devuelve los datos reales; `CIT-9999` devuelve un SOAP Fault con detalle `NO_ENCONTRADO`.
- El SOAP no pide inicio de sesión, igual que el del proyecto base. Por eso no devuelve la cédula del paciente.

## Colecciones

- [insomnia-citas.json](insomnia-citas.json): REST y SOAP, con casos inválidos. En el entorno *Base* se escribe la
  contraseña del administrador y se ejecutan primero los dos inicios de sesión.
- [soapui-citas.xml](soapui-citas.xml): proyecto de SoapUI con código existente, inexistente y vacío.

## Dónde está cada cosa

| Requisito | Archivos |
|---|---|
| R1 Base de datos | `modulo-citas/bd.sql` |
| R2 API en capas | `servidor/.../cita/`: `ControladorCita` → `ServicioCita` (interfaz) → `RepositorioCita`; DTO en `cita/datos/` |
| R3 Regla y validación | `ServicioCitaImpl.verificarAgenda`, `SolicitudCita` (Bean Validation), índice único parcial `uq_cita_odontologo_agenda`, `TraductorErroresBd` |
| R4 Front | `interfaz/src/funcionalidades/citas/` |
| R5 Seguridad | `FiltroJwt` (401, del proyecto base), `@SoloAdministrador` + `InterceptorRol` (403) |
| R6 SOAP | `servidor/.../cita/soap/` |
| R7 Evidencias | commits de la rama, este README e [IA.md](../IA.md) |
