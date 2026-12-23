# Declaración de uso de inteligencia artificial

Este archivo tiene dos partes: el **examen supletorio** (módulo de citas) y, al final, el **proyecto base** VITA.

> Los apartados marcados con ✍️ los completa el estudiante, porque solo él sabe qué cambió y qué escribió a mano.

# Parte A · Examen supletorio: módulo de citas

## 1. Herramientas usadas y su versión

| Herramienta | Versión |
|---|---|
| Claude Code (aplicación de escritorio de Claude) | Modelo Claude Opus 5.6 (`claude-opus-5-6`) |

## 2. Para qué se usó

- Leer la actividad y la rúbrica y ubicar el tema asignado (Tema 1, citas).
- Generar el módulo: base de datos, back REST, seguridad por rol, SOAP y front.
- Generar las colecciones de Insomnia y SoapUI, el README del módulo, el informe en PDF y el borrador de esta declaración.
- Ejecutar pruebas automáticas contra el sistema levantado.

## 3. Prompts principales (copiados tal como se escribieron)

1. > quiero que hagas lo que esta en la en la actividad y lo que pide la rubrica tal cual para asegurar los 10 puntos y poder pasar, mi nombre Juan Arequipa ahi esta mi tema y demas para hacer la actividad

   (Con los dos PDF adjuntos: la rúbrica y el documento del examen.)

2. > al final me das un pdf bien chevere que sea profesional con el link del poryecto subido en git pata que mi profe pueda ver

## 4. Partes asistidas por IA

Todo el código del módulo fue generado por la IA a partir del prompt 1:

- `modulo-citas/bd.sql` y `usuario-prueba.sql`.
- Paquete `com.vita.cita` completo (entidades, repositorios, servicio, controlador, DTO y SOAP).
- `@SoloAdministrador`, `InterceptorRol`, `ExcepcionProhibido` y las nuevas entradas de `TraductorErroresBd`.
- Pantalla y formulario en `interfaz/src/funcionalidades/citas/`.

El inicio de sesión con JWT, `ErrorApi` y los componentes `Campo` y `Hoja` ya existían en el proyecto base.

## 5. Qué modificó el estudiante del código generado ✍️

*Pendiente: describir al menos un cambio propio.*

- Archivo:
- Antes:
- Después:
- Por qué:

## 6. Cómo se verificó

Pruebas ejecutadas por la IA con el sistema levantado (PostgreSQL, back y front):

- **psql:** `bd.sql` corre dos veces seguidas sin errores, y cada restricción (UNIQUE, CHECK, FK, NOT NULL) rechaza un dato inválido.
- **REST:** 43 comprobaciones con éxito: 200, 201 + Location, 204, 400 por campo, 401 en las seis rutas, 403, 404 y 409.
- **Regla de negocio:** 12 peticiones simultáneas para el mismo horario crean una sola cita y las otras 11 reciben 409.
- **SOAP:** WSDL visible, código existente, inexistente y vacío.
- **Front en Chrome:** 17 comprobaciones de crear, editar, eliminar, mensajes por campo y errores 400, 401, 403 y 409.

Verificación del estudiante en Insomnia y SoapUI ✍️: *pendiente (qué peticiones ejecutó y qué obtuvo).*

## 7. Errores o limitaciones de la IA

**Mensaje 409 que no desaparecía.** En la primera versión del formulario, si había un choque de horario y se cambiaba el
odontólogo, el mensaje de error seguía debajo de la fecha aunque el conflicto ya no existiera. Lo encontró la propia IA
al probar el formulario. Se corrigió en `FormularioCita.tsx` con `deps: ['fechaHora']`, que vuelve a validar la fecha
cuando cambia el odontólogo o el estado.

Error o limitación detectada por el estudiante ✍️: *pendiente.*

## 8. Qué decidió y escribió el estudiante sin IA ✍️

*Pendiente.*

---

# Parte B · Proyecto base VITA

> Las secciones marcadas con ✍️ las completa el estudiante: solo él sabe qué cambió a mano y qué escribió sin IA.

### 1. Herramientas y versión

| Herramienta | Versión / modelo | Para qué se usó |
|---|---|---|
| Claude Code (app de escritorio de Claude) | Claude Opus 5.5 (`claude-opus-5-5`) | Generar y refactorizar el back (Spring Boot), el front (React), los scripts SQL, el simulador SOAP, la colección de Insomnia y la documentación; levantar y probar todo en local |
| Claude (chat) | — | Primer prototipo de la idea ("Vida Sana") antes de pasar a Java + React |
| React Bits | reactbits.dev (registro de componentes) | Componentes de animación copiados como código fuente |

### 2. Para qué se usó

- Diseñar la arquitectura por capas (controlador → servicio → repositorio) y por módulos.
- Escribir el CRUD de alimentos con JDBC, JWT, el manejador global de errores y el servicio SOAP.
- Crear `bd.sql` (esquema, restricciones y semilla) y el modelo ER a partir del esquema real.
- Construir la interfaz con React Hook Form + Zod y añadir las animaciones.
- Encontrar y corregir errores al levantar el proyecto.

### 3. Tres prompts usados (copiados tal cual)

1. > vamos a custruir esto y lo vamos a hacer con estos parametros aplicar Solid, java srpingboot, mvc, organizacion de carpetas modular y el front tiene que ser unico bien estrurado usa las skill diseño y busca mas si es necesario, al final en visual studio code el azul abre las dos carpetas en una front el otra backend y que corra en localhost

2. > a ver Back en una sola carpeta, front en una sola carepte y la base de datoss en dvber, todo que estar separado, todo en español nombres de carpetas, comentarios y codigo pero todo, cuando termines abres la carpeta dle front la del back separado en vs e azul y base de datso en dvber con los scripts de consulta

3. > revisa y mira que este todo lo que pide y la rubirca bien cumplida adiocnal merjoa la interfaz mejora todo https://reactbits.dev/ de ese link saca todas las aniamciones posibles para que sea vea inceeible todo

### 4. Qué generó la IA y qué modificó el estudiante

**Generado por la IA:** la estructura de paquetes del servidor, los controladores, servicios y repositorios,
`JdbcRepositorioAlimento`, `FiltroJwt`, `ServicioSoapAlimentos`, `bd.sql`, las pantallas de React y el simulador NutriRed.

**Modificado por el estudiante** ✍️ *(describe al menos un cambio concreto, con el antes y el después).* Ejemplo de formato:

```
Archivo: ...
Antes:   ...
Después: ...
Por qué: ...
```

### 5. Errores de la IA detectados y cómo se corrigieron

**a) Error 403 "La página expiró" al iniciar sesión (lo detectó el estudiante).**
Al abrir la app, el estudiante no podía entrar y veía un 403. La IA había configurado la interfaz en el puerto 5173,
pero ese puerto ya lo ocupaba la interfaz de **otro proyecto** (con protección CSRF), así que el navegador estaba
hablando con la aplicación equivocada. Corrección: la interfaz de VITA pasó al puerto **5180** con `strictPort: true`
(si el puerto está ocupado, Vite falla en vez de cambiarse a otro en silencio) y se agregó ese origen al CORS.

**b) `INSERT` dentro de una transacción de solo lectura.**
`GET /api/perfil` respondía 500: *"no se puede ejecutar INSERT en una transacción de sólo lectura"*. La IA había marcado
`@Transactional(readOnly = true)` en un método que crea el perfil si no existe. Corrección: quitar `readOnly` en ese método.

**c) SOAP Fault vacío.**
Las respuestas correctas del SOAP funcionaban, pero cuando había un error el cliente recibía un 500 **sin cuerpo**.
En el registro del servidor aparecía `ClassNotFoundException: org.glassfish.jaxb.runtime.v2.ContextFactory`: los hilos del
servidor HTTP de JAX-WS no veían las librerías empaquetadas dentro del jar de Spring Boot. Corrección en
`PublicadorSoap`: publicar el endpoint con un `Executor` propio cuyos hilos usan el cargador de clases de la aplicación.

**d) Renombrado automático que rompió imports.**
Al traducir el código al español, un script de la IA reemplazó palabras también dentro de los `import` de librerías
(por ejemplo `org.springframework.data.jpa.repositorio`), y el proyecto dejó de compilar. Corrección: restaurar la copia
de seguridad y repetir el renombrado sin tocar las líneas `import`.

### 6. Partes escritas sin IA ✍️

*(El estudiante indica aquí qué partes escribió él mismo: por ejemplo la idea y los datos personales del plan,
el script de validación de cédula que trajo de clase, la conclusión del README, etc.)*
