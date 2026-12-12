// Ayudas compartidas por los formularios (React Hook Form + Zod).
import { z } from 'zod'
import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { ErrorApi } from '../conexion/cliente'

/**
 * Número desde un input: '' significa "vacío" (falla con el mensaje de obligatorio),
 * y un texto que no es número también falla. Así el usuario ve un mensaje claro por campo.
 */
export const numero = (obligatorio: string) =>
  z.preprocess(
    (v) => (v === '' || v === null || v === undefined ? undefined : typeof v === 'string' ? Number(v.replace(',', '.')) : v),
    z.number({ error: (i) => (i.input === undefined ? obligatorio : 'Escribe un número válido') }),
  )

/** Máximo de decimales permitido (p. ej. 2 para dinero). */
export const decimales = (n: number) => (v: number) => Math.round(v * 10 ** n) === v * 10 ** n

/**
 * Tercera barrera: si el servidor rechaza (400 por Bean Validation o 409 por UNIQUE/CHECK),
 * pone cada mensaje en su campo. Devuelve el mensaje general para mostrarlo arriba del formulario.
 */
export function aplicarErroresServidor<T extends FieldValues>(
  error: unknown, setError: UseFormSetError<T>, campos: readonly string[],
): string {
  if (error instanceof ErrorApi) {
    let sinCampo = ''
    for (const [campo, mensaje] of Object.entries(error.errores)) {
      if (campos.includes(campo)) setError(campo as Path<T>, { type: 'servidor', message: mensaje }, { shouldFocus: true })
      else sinCampo = mensaje
    }
    return Object.keys(error.errores).length && !sinCampo ? '' : sinCampo || error.message
  }
  return 'No se pudo completar la acción'
}
