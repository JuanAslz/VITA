// Cliente HTTP hacia el servidor (REST /api/v1).
// Tras iniciar sesión guardamos el JWT y lo enviamos en "Authorization: Bearer <token>".
const CLAVE_SESION = 'vita-sesion'
const BASE = '/api/v1'

export interface Sesion { token: string; codigo: string; nombre: string; usuario: string; rol: string }

/** Error de la API con el mensaje general y los errores por campo (ErrorApi del servidor). */
export class ErrorApi extends Error {
  readonly estado: number
  readonly errores: Record<string, string>
  constructor(estado: number, mensaje: string, errores: Record<string, string> = {}) {
    super(mensaje)
    this.estado = estado
    this.errores = errores
  }
}

export function obtenerSesion(): Sesion | null {
  try {
    const texto = localStorage.getItem(CLAVE_SESION)
    return texto ? (JSON.parse(texto) as Sesion) : null
  } catch { return null }
}

export function guardarSesion(sesion: Sesion) {
  try { localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion)) } catch { /* sin almacenamiento */ }
}

export function haySesion(): boolean {
  return !!obtenerSesion()?.token
}

export function cerrarSesion() {
  try {
    localStorage.removeItem(CLAVE_SESION)
    localStorage.removeItem('vita-codigo') // clave de la versión anterior
  } catch { /* sin almacenamiento */ }
}

export interface Respuesta<T> { datos: T; cabeceras: Headers }

async function peticion<T>(metodo: string, ruta: string, cuerpo?: unknown): Promise<Respuesta<T>> {
  const cabeceras: Record<string, string> = { 'Content-Type': 'application/json' }
  const token = obtenerSesion()?.token
  if (token) cabeceras.Authorization = `Bearer ${token}`

  let respuesta: Response
  try {
    respuesta = await fetch(`${BASE}${ruta}`, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    })
  } catch {
    throw new ErrorApi(0, 'No hay conexión con el servidor')
  }

  if (!respuesta.ok) {
    let mensaje = `Error ${respuesta.status}`
    let errores: Record<string, string> = {}
    try {
      const datos = await respuesta.json()
      if (datos?.mensaje) mensaje = datos.mensaje
      if (datos?.errores) errores = datos.errores
    } catch { /* respuesta sin cuerpo JSON */ }
    // Token vencido o inválido en una ruta protegida: volvemos al acceso.
    if (respuesta.status === 401 && token && !ruta.startsWith('/autenticacion')) {
      cerrarSesion()
      window.location.reload()
    }
    throw new ErrorApi(respuesta.status, mensaje, errores)
  }

  const texto = respuesta.status === 204 ? '' : await respuesta.text()
  return { datos: (texto ? JSON.parse(texto) : undefined) as T, cabeceras: respuesta.headers }
}

export const http = {
  obtener: async <T>(ruta: string) => (await peticion<T>('GET', ruta)).datos,
  obtenerConCabeceras: <T>(ruta: string) => peticion<T>('GET', ruta),
  enviar: async <T>(ruta: string, cuerpo?: unknown) => (await peticion<T>('POST', ruta, cuerpo)).datos,
  actualizar: async <T>(ruta: string, cuerpo?: unknown) => (await peticion<T>('PUT', ruta, cuerpo)).datos,
  eliminar: async <T>(ruta: string) => (await peticion<T>('DELETE', ruta)).datos,
}
