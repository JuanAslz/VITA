# VITA

Aplicación de salud y entrenamiento: nutrición, catálogo de alimentos, entreno de lunes a viernes, agua y progreso.

> **Examen supletorio LP2:** el módulo nuevo de citas (consultorio odontológico) está documentado en [modulo-citas/README.md](modulo-citas/README.md).

Proyecto personal de **Lenguaje de Programación 2**. Todo el código, carpetas, tablas y comentarios están en español.

```
VITA/
├── servidor/            Back: Java 21 · Spring Boot 3.4 · capas + SOLID (REST :8080, SOAP :8081)
├── interfaz/            Front: React 19 + Vite + TypeScript (:5180)
├── simulador-nutrired/  Sistema externo simulado "NutriRed" que consume el SOAP (:5190)
├── base-de-datos/       PostgreSQL: crear-base.sql, bd.sql (esquema + semilla), consultas.sql
├── docs/                Modelo ER, colección de Insomnia
├── IA.md                Uso de inteligencia artificial
└── legado-nodejs/       Versiones anteriores (no se usan; fuera de Git)
```

## Requisitos

| Herramienta | Versión probada |
|---|---|
| JDK | 21 o superior (probado con 25) |
| Maven | 3.9 |
| Node.js | 20 o superior (probado con 24) |
| PostgreSQL | 14 o superior (probado con 18) |

---

## 1. Base de datos

Una sola vez, como superusuario, crea el usuario `vita` y la base `vitadb`:

```powershell
psql -U postgres -h localhost -f base-de-datos/crear-base.sql
```

Pon una contraseña al usuario `vita` (la misma irá en `servidor/.env`):

```powershell
psql -U postgres -h localhost -c "ALTER ROLE vita PASSWORD 'tu-clave'"
```

Crea las tablas y carga la semilla (se puede volver a correr: borra y recrea todo):

```powershell
psql -U vita -h localhost -d vitadb -f base-de-datos/bd.sql
```

- 18 tablas, todas con `BIGINT GENERATED ALWAYS AS IDENTITY`, `REFERENCES`, `NOT NULL`, `UNIQUE` (cédula, usuario, código) y `CHECK`.
- Dinero en `NUMERIC(10,2)` (`precio_referencial`), fechas en `DATE`/`TIMESTAMP`, nombres en `snake_case`.
- Columna `origen` (`VITA` o `NUTRIRED`) para saber qué registros llegaron del sistema externo.
- Semilla con 5 o más filas en **cada** tabla. Modelo ER: [docs/modelo-er.md](docs/modelo-er.md).
- En DBeaver: conexión a `localhost:5432`, base `vitadb`, usuario `vita`; abre [base-de-datos/consultas.sql](base-de-datos/consultas.sql).

## 2. Servidor (back)

Los secretos van en `servidor/.env`, que **no** se sube a Git. Copia la plantilla y complétala:

```powershell
Copy-Item servidor/.env.ejemplo servidor/.env
```

| Variable | Para qué |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL |
| `JWT_SECRETO` | Clave para firmar el JWT (mínimo 32 caracteres) |
| `ADMIN_USUARIO`, `ADMIN_CONTRASENA` | Al arrancar, el servidor asigna esta contraseña al administrador (usuario `juan` de la semilla) |
| `IA_PROVEEDOR`, `GEMINI_API_KEY` | Análisis de comida por foto. `gemini` usa el plan gratuito de Google AI Studio (aistudio.google.com); si un modelo está saturado prueba el siguiente de `GEMINI_MODELO`. Con `claude` usa `ANTHROPIC_API_KEY` |
| `VAPID_*` | Opcionales: avisos push |

Arranca:

```powershell
cd servidor; mvn spring-boot:run
```

- REST: `http://localhost:8080/api/v1/...` (todas las rutas piden `Authorization: Bearer <token>` menos acceso y salud).
- SOAP: `http://localhost:8081/soap/alimentos` · WSDL en `http://localhost:8081/soap/alimentos?wsdl`.
- Si vuelves a correr `bd.sql`, reinicia el servidor para que vuelva a asignar la contraseña del administrador.

## 3. Interfaz (front)

```powershell
cd interfaz; npm install; npm run dev
```

Abre `http://localhost:5180`. Entra con el usuario `juan` y la contraseña que pusiste en `ADMIN_CONTRASENA`, o crea una cuenta (pide una cédula ecuatoriana válida).

## 4. Simulador del sistema externo (NutriRed)

```powershell
cd simulador-nutrired; npm install; npm run dev
```

Abre `http://localhost:5190`. Es otra aplicación, con su propio nombre, puerto y aspecto. Arma los sobres SOAP a mano
(`Content-Type: text/xml`), muestra la petición y la respuesta XML, y:

- **Consultar**: pide un alimento real por código (`ALI-001`).
- **Registrar**: envía un alimento; aparece en la pantalla **Alimentos** de VITA con el sello *NutriRed*.
- **Probar datos inválidos**: VITA responde un **SOAP Fault** y el simulador marca cada campo.

## 5. Probar la API con Insomnia

Importa [docs/insomnia-vita.json](docs/insomnia-vita.json). En el entorno *Base* escribe la contraseña del administrador;
el token se toma solo de la petición de inicio de sesión. Incluye casos correctos y de error (400, 401, 404, 409) y las operaciones SOAP.

---

## Arquitectura del servidor

Capas: **Controlador delgado → Servicio (interfaz inyectada por constructor) → Repositorio**, con DTO de entrada y salida.
Cada módulo vive en su paquete (`com.vita.<módulo>`).

| Módulo | Qué hace |
|---|---|
| `alimento` | **CRUD principal.** `modelo`, `repositorio` (JDBC con `PreparedStatement`), `servicio`, `datos` (DTO), `mapeador`, `excepcion`, `controlador`, `soap` |
| `autenticacion` | Inicio de sesión y registro, contraseñas PBKDF2, cédula ecuatoriana (módulo 10) |
| `seguridad` | Emisión y validación del JWT (`FiltroJwt`) |
| `comun` | `ErrorApi`, manejador global (`@RestControllerAdvice`), traductor de errores de PostgreSQL |
| `nutricion` | Recetas y registro de comidas (cabecera + detalle en una **transacción JDBC** con `commit`/`rollback`) |
| `entrenamiento`, `progreso`, `agua`, `perfil` | Programa L–V, cargas, peso, agua y metas |
| `notificaciones`, `foto` | Avisos push y estimación por foto (opcionales) |

### Endpoints del CRUD

| Método | Ruta | Respuestas |
|---|---|---|
| `GET` | `/api/v1/alimentos?busqueda=&categoriaId=&pagina=&tamano=` | 200 + cabecera `X-Total-Count` |
| `GET` | `/api/v1/alimentos/{id}` | 200 · 404 |
| `POST` | `/api/v1/alimentos` | **201 + Location** · 400 · 409 |
| `PUT` | `/api/v1/alimentos/{id}` | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/v1/alimentos/{id}` | **204** · 404 · 409 (si lo usa una receta) |
| `GET` | `/api/v1/categorias` | 200 (tabla relacionada para el select y el filtro) |

Todos los errores salen con el mismo formato:

```json
{ "estado": 400, "error": "Bad Request", "mensaje": "Revisa los datos marcados",
  "ruta": "/api/v1/alimentos", "errores": { "codigo": "Usa el formato ALI-000 (3 a 6 dígitos)" } }
```

### Tres barreras de validación

1. **Front**: React Hook Form + Zod; mensaje debajo de cada campo y botón *Guardar* deshabilitado mientras haya errores.
2. **Back**: Bean Validation con `@Valid` (y `@Validated` en el servicio, para que el SOAP pase por las mismas reglas); 400 con un mensaje por campo que el front pinta en su input.
3. **Base de datos**: `UNIQUE` y `CHECK`; si algo se escapa, se traduce a **409** (REST) o a un **SOAP Fault**.

### SOAP

`@WebService` publicado con `Endpoint.publish` en el puerto 8081. Operaciones `consultarAlimento(codigo)` y
`registrarAlimento(alimento)`; ambas llaman al **mismo** `ServicioAlimento` que usa el REST. Errores como
`AlimentoFault` (`@WebFault`) con detalle `VALIDACION`, `DUPLICADO` o `NO_ENCONTRADO`.

## Interfaz

- React Router con cinco secciones: Inicio, Nutrición, **Alimentos** (CRUD), Entreno y Progreso.
- Sesión con JWT guardado en el navegador; si el token vence, vuelve al acceso.
- Animaciones de [React Bits](https://reactbits.dev) instaladas como código fuente en `interfaz/src/componentes/reactbits/`:
  Aurora, SplitText, BlurText, RotatingText, ShinyText, GradientText, DecryptedText, CountUp, AnimatedContent,
  FadeContent, SpotlightCard, GlareHover, StarBorder, ClickSpark, Magnet y Dock. Todas respetan
  "reducir movimiento" del sistema operativo.

---

## Conclusión

> *(Esta sección la redacta el estudiante con sus propias palabras: qué aprendió, qué fue lo más difícil y qué mejoraría.)*
