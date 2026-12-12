# Uso de inteligencia artificial en VITA

> Las secciones marcadas con ✍️ las completa el estudiante: solo él sabe qué cambió a mano y qué escribió sin IA.

## 1. Herramientas y versión

| Herramienta | Versión / modelo | Para qué se usó |
|---|---|---|
| Claude Code (app de escritorio de Claude) | Claude Opus 5.5 (`claude-opus-5-5`) | Generar y refactorizar el back (Spring Boot), el front (React), los scripts SQL, el simulador SOAP, la colección de Insomnia y la documentación; levantar y probar todo en local |
| Claude (chat) | — | Primer prototipo de la idea ("Vida Sana") antes de pasar a Java + React |
| React Bits | reactbits.dev (registro de componentes) | Componentes de animación copiados como código fuente |

## 2. Para qué se usó

- Diseñar la arquitectura por capas (controlador → servicio → repositorio) y por módulos.
- Escribir el CRUD de alimentos con JDBC, JWT, el manejador global de errores y el servicio SOAP.
- Crear `bd.sql` (esquema, restricciones y semilla) y el modelo ER a partir del esquema real.
- Construir la interfaz con React Hook Form + Zod y añadir las animaciones.
- Encontrar y corregir errores al levantar el proyecto.

## 3. Tres prompts usados (copiados tal cual)

1. > vamos a custruir esto y lo vamos a hacer con estos parametros aplicar Solid, java srpingboot, mvc, organizacion de carpetas modular y el front tiene que ser unico bien estrurado usa las skill diseño y busca mas si es necesario, al final en visual studio code el azul abre las dos carpetas en una front el otra backend y que corra en localhost

2. > a ver Back en una sola carpeta, front en una sola carepte y la base de datoss en dvber, todo que estar separado, todo en español nombres de carpetas, comentarios y codigo pero todo, cuando termines abres la carpeta dle front la del back separado en vs e azul y base de datso en dvber con los scripts de consulta

3. > revisa y mira que este todo lo que pide y la rubirca bien cumplida adiocnal merjoa la interfaz mejora todo https://reactbits.dev/ de ese link saca todas las aniamciones posibles para que sea vea inceeible todo

## 4. Qué generó la IA y qué modificó el estudiante

**Generado por la IA:** la estructura de paquetes del servidor, los controladores, servicios y repositorios,
`JdbcRepositorioAlimento`, `FiltroJwt`, `ServicioSoapAlimentos`, `bd.sql`, las pantallas de React y el simulador NutriRed.

**Modificado por el estudiante** ✍️ *(describe al menos un cambio concreto, con el antes y el después).* Ejemplo de formato:

```
Archivo: ...
Antes:   ...
Después: ...
Por qué: ...
```

## 5. Errores de la IA detectados y cómo se corrigieron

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

## 6. Partes escritas sin IA ✍️

*(El estudiante indica aquí qué partes escribió él mismo: por ejemplo la idea y los datos personales del plan,
el script de validación de cédula que trajo de clase, la conclusión del README, etc.)*
