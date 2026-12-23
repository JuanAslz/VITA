// Primera barrera: las mismas reglas que SolicitudCita.java (Bean Validation) y que los CHECK de bd.sql.
import { z } from 'zod'
import { numero } from '../../utilidades/formularios'

export const ESTADOS_CITA = ['AGENDADA', 'ATENDIDA', 'CANCELADA'] as const

export const esquemaCita = z.object({
  codigo: z.string().trim().toUpperCase().min(1, 'El código es obligatorio').regex(/^CIT-\d{4}$/, 'Usa el formato CIT-0001'),
  pacienteNombre: z.string().trim().min(1, 'El nombre del paciente es obligatorio')
    .min(3, 'Entre 3 y 80 caracteres').max(80, 'Entre 3 y 80 caracteres'),
  cedula: z.string().trim().min(1, 'La cédula es obligatoria').regex(/^\d{10}$/, 'La cédula debe tener 10 dígitos'),
  fechaHora: z.string().min(1, 'La fecha y hora son obligatorias'),
  duracionMin: numero('La duración es obligatoria')
    .pipe(z.number().int('Escribe minutos enteros').min(15, 'Mínimo 15 minutos').max(120, 'Máximo 120 minutos')),
  estado: z.enum(ESTADOS_CITA, 'Elige un estado'),
  odontologoId: numero('Elige un odontólogo').pipe(z.number().int().positive('Elige un odontólogo')),
})

export type EntradaCita = z.input<typeof esquemaCita>
export type SalidaCita = z.output<typeof esquemaCita>

export const CAMPOS_CITA = ['codigo', 'pacienteNombre', 'cedula', 'fechaHora', 'duracionMin', 'estado', 'odontologoId'] as const
