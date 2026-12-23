// Rutas de la API REST (/api/v1), agrupadas por funcionalidad.
import { http, type Sesion } from './cliente'
import type {
  Perfil, Alimento, Categoria, DatosAlimento, PaginaAlimentos, Receta, RanuraComida, RegistroComida,
  ResumenNutricion, Dia, Sesion as SesionEntreno, ResumenProgreso, RegistroPeso, AguaDia, EstimacionAlimento,
  Cita, DatosCita, Odontologo,
} from './tipos'

export const api = {
  autenticacion: {
    iniciarSesion: (usuario: string, contrasena: string) =>
      http.enviar<Sesion>('/autenticacion/iniciar-sesion', { usuario, contrasena }),
    registrar: (datos: { usuario: string; contrasena: string; nombre: string; cedula: string }) =>
      http.enviar<Sesion>('/autenticacion/registrar', datos),
  },

  perfil: {
    obtener: () => http.obtener<Perfil>('/perfil'),
    actualizar: (datos: Partial<Perfil>) => http.actualizar<Perfil>('/perfil', datos),
  },

  /** CRUD de la entidad principal. */
  alimentos: {
    listar: async (filtro: { busqueda?: string; categoriaId?: number | null; pagina?: number; tamano?: number }) => {
      const p = new URLSearchParams()
      if (filtro.busqueda?.trim()) p.set('busqueda', filtro.busqueda.trim())
      if (filtro.categoriaId) p.set('categoriaId', String(filtro.categoriaId))
      p.set('pagina', String(filtro.pagina ?? 0))
      p.set('tamano', String(filtro.tamano ?? 10))
      const r = await http.obtenerConCabeceras<Alimento[]>(`/alimentos?${p}`)
      return { contenido: r.datos, total: Number(r.cabeceras.get('X-Total-Count') ?? r.datos.length) } as PaginaAlimentos
    },
    obtener: (id: number) => http.obtener<Alimento>(`/alimentos/${id}`),
    crear: (datos: DatosAlimento) => http.enviar<Alimento>('/alimentos', datos),
    actualizar: (id: number, datos: DatosAlimento) => http.actualizar<Alimento>(`/alimentos/${id}`, datos),
    eliminar: (id: number) => http.eliminar<void>(`/alimentos/${id}`),
  },

  /** Tabla relacionada: alimenta el select y el filtro. */
  categorias: {
    listar: () => http.obtener<Categoria[]>('/categorias'),
  },

  /** Módulo de citas del consultorio odontológico. */
  citas: {
    listar: () => http.obtener<Cita[]>('/citas'),
    crear: (datos: DatosCita) => http.enviar<Cita>('/citas', datos),
    actualizar: (id: number, datos: DatosCita) => http.actualizar<Cita>(`/citas/${id}`, datos),
    eliminar: (id: number) => http.eliminar<void>(`/citas/${id}`),
  },

  /** Tabla relacionada: alimenta el select del formulario de citas. */
  odontologos: {
    listar: () => http.obtener<Odontologo[]>('/odontologos'),
  },

  recetas: {
    listar: () => http.obtener<Receta[]>('/recetas'),
  },

  comidas: {
    ranuras: () => http.obtener<RanuraComida[]>('/comidas/ranuras'),
    listar: (fecha: string) => http.obtener<RegistroComida[]>(`/comidas?fecha=${fecha}`),
    agregar: (datos: unknown) => http.enviar<RegistroComida>('/comidas', datos),
    quitar: (id: number) => http.eliminar<void>(`/comidas/${id}`),
    resumen: (fecha: string) => http.obtener<ResumenNutricion>(`/comidas/resumen?fecha=${fecha}`),
  },

  entrenamiento: {
    programa: () => http.obtener<Dia[]>('/entrenamiento/programa'),
    sesion: (fecha: string) => http.obtener<SesionEntreno>(`/entrenamiento/sesion?fecha=${fecha}`),
    alternarHecho: (fecha: string, diaId: string) =>
      http.enviar<SesionEntreno>('/entrenamiento/sesion/alternar-hecho', { fecha, diaId }),
    guardarSeries: (fecha: string, diaId: string, claveEjercicio: string,
                    seriesRegistradas: { serie: number; kg: number | null; reps: number | null }[]) =>
      http.actualizar<SesionEntreno>('/entrenamiento/sesion/series', { fecha, diaId, claveEjercicio, seriesRegistradas }),
    mover: (fecha: string, diaId: string) => http.enviar<void>('/entrenamiento/mover', { fecha, diaId }),
  },

  progreso: {
    resumen: () => http.obtener<ResumenProgreso>('/progreso/resumen'),
    agregarPeso: (fecha: string, kg: number) => http.enviar<RegistroPeso>('/progreso/pesos', { fecha, kg }),
    quitarPeso: (id: number) => http.eliminar<void>(`/progreso/pesos/${id}`),
  },

  agua: {
    dia: (fecha: string) => http.obtener<AguaDia>(`/agua?fecha=${fecha}`),
    agregar: (fecha: string, ml: number, hora: string) => http.enviar<AguaDia>('/agua', { fecha, ml, hora }),
    quitar: (id: number) => http.eliminar<void>(`/agua/${id}`),
  },

  foto: {
    estado: () => http.obtener<{ configurado: boolean }>('/foto/estado'),
    analizar: (imagen: string, tipoMime: string) =>
      http.enviar<{ items: EstimacionAlimento[] }>('/foto/analizar', { imagen, tipoMime }),
  },
}
