// Primera barrera de validación del acceso (las mismas reglas que SolicitudRegistro en el servidor).
import { z } from 'zod'
import { esCedulaValida } from '../../utilidades/cedula'

export const esquemaLogin = z.object({
  usuario: z.string().trim().min(1, 'Escribe tu usuario'),
  contrasena: z.string().min(1, 'Escribe tu contraseña'),
})

export const esquemaRegistro = z
  .object({
    nombre: z.string().trim().min(1, 'Escribe tu nombre').max(60, 'Máximo 60 caracteres'),
    cedula: z.string()
      .regex(/^\d{10}$/, 'Debe tener 10 dígitos')
      .refine(esCedulaValida, 'La cédula no es válida'),
    usuario: z.string().trim()
      .min(3, 'Entre 3 y 30 caracteres').max(30, 'Entre 3 y 30 caracteres')
      .regex(/^[a-zA-Z0-9_.]+$/, 'Solo letras, números, punto o guion bajo'),
    contrasena: z.string().min(4, 'Mínimo 4 caracteres').max(100, 'Máximo 100 caracteres'),
    confirmar: z.string(),
  })
  .refine((d) => d.contrasena === d.confirmar, { path: ['confirmar'], message: 'Las contraseñas no coinciden' })

export type DatosLogin = z.infer<typeof esquemaLogin>
export type DatosRegistro = z.infer<typeof esquemaRegistro>
