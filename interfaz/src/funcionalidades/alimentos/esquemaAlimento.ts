// Primera barrera: las mismas reglas que SolicitudAlimento.java (Bean Validation) y que los CHECK de bd.sql.
import { z } from 'zod'
import { decimales, numero } from '../../utilidades/formularios'

const gramos = (nombre: string) =>
  numero(`${nombre} es obligatorio`)
    .pipe(z.number().min(0, 'No puede ser negativo').max(100, 'Máximo 100 g').refine(decimales(1), 'Máximo un decimal'))

export const esquemaAlimento = z
  .object({
    codigo: z.string().trim().toUpperCase().regex(/^ALI-\d{3,6}$/, 'Usa el formato ALI-000 (3 a 6 dígitos)'),
    nombre: z.string().trim().min(2, 'Entre 2 y 80 caracteres').max(80, 'Entre 2 y 80 caracteres'),
    categoriaId: numero('Elige una categoría').pipe(z.number().int().positive('Elige una categoría')),
    kcal: numero('Las kcal son obligatorias')
      .pipe(z.number().min(0, 'No puede ser negativo').max(900, 'Máximo 900 kcal por 100 g').refine(decimales(1), 'Máximo un decimal')),
    proteina: gramos('La proteína'),
    carbohidratos: gramos('Los carbohidratos'),
    grasa: gramos('La grasa'),
    precioReferencial: numero('El precio es obligatorio')
      .pipe(z.number().min(0, 'No puede ser negativo').max(9999.99, 'Máximo 9999.99').refine(decimales(2), 'Máximo dos decimales')),
  })
  .refine((d) => d.proteina + d.carbohidratos + d.grasa <= 100, {
    path: ['grasa'],
    message: 'Proteína + carbohidratos + grasa no pueden sumar más de 100 g',
  })

export type EntradaAlimento = z.input<typeof esquemaAlimento>
export type SalidaAlimento = z.output<typeof esquemaAlimento>

export const CAMPOS_ALIMENTO = ['codigo', 'nombre', 'categoriaId', 'kcal', 'proteina', 'carbohidratos', 'grasa', 'precioReferencial'] as const
