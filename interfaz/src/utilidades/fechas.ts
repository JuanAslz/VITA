// Utilidades de fecha en la zona horaria de Ecuador continental.
const ZONA = 'America/Guayaquil'
export const DIA_SEMANA = ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado']
export const MES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic']

/** Fecha de hoy en formato AAAA-MM-DD, en hora de Ecuador. */
export function hoyZona(): string {
  return new Date().toLocaleDateString('en-CA', { timeZone: ZONA })
}

/** Hora actual HH:MM, en hora de Ecuador. */
export function ahoraHM(): string {
  return new Date().toLocaleTimeString('es-EC', { timeZone: ZONA, hour12: false, hour: '2-digit', minute: '2-digit' })
}

function parsear(fecha: string): Date {
  const [anio, mes, dia] = fecha.split('-').map(Number)
  return new Date(anio, mes - 1, dia)
}

/** Suma (o resta) días a una fecha AAAA-MM-DD. */
export function sumarDias(fecha: string, dias: number): string {
  const f = parsear(fecha)
  f.setDate(f.getDate() + dias)
  const p = (v: number) => String(v).padStart(2, '0')
  return `${f.getFullYear()}-${p(f.getMonth() + 1)}-${p(f.getDate())}`
}

export function diaSemana(fecha: string): string {
  return DIA_SEMANA[parsear(fecha).getDay()]
}

/** Formato corto: "17 nov". */
export function formatoCorto(fecha: string): string {
  const f = parsear(fecha)
  return `${f.getDate()} ${MES[f.getMonth()]}`
}

/** Formato largo: "Hoy", "Ayer" o "jueves, 17 nov". */
export function formatoLargo(fecha: string): string {
  const hoy = hoyZona()
  if (fecha === hoy) return 'Hoy'
  if (fecha === sumarDias(hoy, -1)) return 'Ayer'
  const f = parsear(fecha)
  return `${DIA_SEMANA[f.getDay()]}, ${f.getDate()} ${MES[f.getMonth()]}`
}

export function saludo(): string {
  const hora = Number(ahoraHM().slice(0, 2))
  return hora < 12 ? 'Buenos días' : hora < 19 ? 'Buenas tardes' : 'Buenas noches'
}
