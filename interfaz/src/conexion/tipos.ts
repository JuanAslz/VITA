// Tipos de los datos que intercambian la interfaz y el servidor (espejo de los DTO del servidor).

export interface Perfil {
  nombre: string; sexo: string; actividad: string
  edad: number | null; alturaCm: number | null
  pesoKg: number | null; metaKg: number | null
  metaAguaMl: number; confirmado: boolean
  imc: number | null; tdeeMantener: number | null; tdeeDeficit: number | null; proteinaMetaG: number | null
}

export type Origen = 'VITA' | 'NUTRIRED'

/** Alimento del catálogo (entidad principal del CRUD). Valores por 100 g. */
export interface Alimento {
  id: number; codigo: string; nombre: string
  categoriaId: number; categoriaNombre: string
  kcal: number; proteina: number; carbohidratos: number; grasa: number
  precioReferencial: number; origen: Origen
  creadoEn: string; actualizadoEn: string | null
}

/** Lo que se envía al crear o editar (SolicitudAlimento en el servidor). */
export interface DatosAlimento {
  codigo: string; nombre: string; categoriaId: number
  kcal: number; proteina: number; carbohidratos: number; grasa: number; precioReferencial: number
}

export interface PaginaAlimentos { contenido: Alimento[]; total: number }

export interface Categoria { id: number; codigo: string; nombre: string }

// --- Módulo de citas (consultorio odontológico) ---
export type EstadoCita = 'AGENDADA' | 'ATENDIDA' | 'CANCELADA'

/** Lo que se envía al crear o editar (SolicitudCita en el servidor). */
export interface DatosCita {
  codigo: string; pacienteNombre: string; cedula: string
  fechaHora: string; duracionMin: number; estado: EstadoCita; odontologoId: number
}

/** Lo que devuelve la API (RespuestaCita): los mismos datos más el id y el nombre del odontólogo. */
export interface Cita extends DatosCita { id: number; odontologoNombre: string }

export interface Odontologo { id: number; nombre: string; valorConsulta: number }

export interface IngredienteReceta { alimentoId: number; nombre: string; gramos: number; nota: string }

export interface Receta {
  id: number; nombre: string; porciones: number
  kcal: number; proteina: number; carbohidratos: number; grasa: number
  ingredientes: IngredienteReceta[]
}

export interface RanuraComida { id: number; claveRanura: string; nombre: string; hora: string; orden: number }
export interface ItemComida { nombre: string; gramos: number }

export interface RegistroComida {
  id: number; fecha: string; claveRanura: string; nombre: string
  kcal: number; proteina: number; carbohidratos: number; grasa: number
  estimado: boolean; hora: string; items: ItemComida[]
}

export interface ResumenNutricion {
  fecha: string; kcal: number; proteina: number; carbohidratos: number; grasa: number
  comidasRegistradas: number
}

export interface Ejercicio {
  claveEjercicio: string; nombre: string; grupo: string; tecnica: string
  series: string; reps: string; descanso: string; casa: string; sustituciones: string[]
}

export interface Dia { diaId: string; nombre: string; tipo: string; foco: string; ejercicios: Ejercicio[] }
export interface Serie { serie: number; kg: number | null; reps: number | null }

export interface Sesion {
  fecha: string; diaId: string | null; nombre: string | null; hecho: boolean
  seriesRegistradas: Record<string, Serie[]>; anterior: Record<string, Serie[]>
}

export interface SerieCarga { claveEjercicio: string; nombre: string; puntos: { fecha: string; kgMaximo: number }[] }

export interface RegistroPeso { id: number; fecha: string; kg: number }

export interface ResumenProgreso {
  kgActual: number | null; fechaActual: string | null; metaKg: number | null; aLaMeta: number | null
  sesionesUltimas4Semanas: number; pesos: RegistroPeso[]; cargas: SerieCarga[]
}

export interface RegistroAgua { id: number; ml: number; hora: string }
export interface AguaDia { fecha: string; totalMl: number; entradas: RegistroAgua[] }

export interface EstimacionAlimento {
  nombre: string; g: number; kcal: number; proteina: number; carbohidratos: number; grasa: number
}
