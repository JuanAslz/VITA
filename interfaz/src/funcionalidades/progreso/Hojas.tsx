import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { api } from '../../conexion/rutas'
import type { Perfil } from '../../conexion/tipos'
import { hoyZona } from '../../utilidades/fechas'
import { aplicarErroresServidor, decimales, numero } from '../../utilidades/formularios'
import { Hoja } from '../../componentes/Hoja'
import { Campo } from '../../componentes/Campo'
import { usarAviso } from '../../componentes/Aviso'

const kg = (obligatorio: string) =>
  numero(obligatorio).pipe(z.number().min(20, 'Mínimo 20 kg').max(400, 'Máximo 400 kg').refine(decimales(1), 'Máximo un decimal'))

// ---------------------------------------------------------------- peso
const esquemaPeso = z.object({
  fecha: z.string().min(1, 'Elige la fecha').refine((f) => f <= hoyZona(), 'No puede ser una fecha futura'),
  kg: kg('Escribe tu peso'),
})

export function HojaPeso({ ultimoKg, alCerrar, alGuardar }: { ultimoKg: number | null; alCerrar: () => void; alGuardar: () => void }) {
  const aviso = usarAviso()
  const [errorGeneral, setErrorGeneral] = useState('')
  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } =
    useForm<z.input<typeof esquemaPeso>, unknown, z.output<typeof esquemaPeso>>({
      resolver: zodResolver(esquemaPeso), mode: 'onChange',
      defaultValues: { fecha: hoyZona(), kg: ultimoKg != null ? String(ultimoKg) : '' },
    })

  const guardar = handleSubmit(async (d) => {
    try {
      await api.progreso.agregarPeso(d.fecha, d.kg)
      aviso('Peso guardado'); alGuardar()
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, ['fecha', 'kg']))
    }
  })

  return (
    <Hoja titulo="Registrar peso" alCerrar={alCerrar}>
      <form onSubmit={guardar} noValidate>
        <Campo etiqueta="Fecha" error={errors.fecha}>{(p) => <input {...p} {...register('fecha')} type="date" max={hoyZona()} />}</Campo>
        <Campo etiqueta="Peso (kg)" error={errors.kg}>{(p) => <input {...p} {...register('kg')} inputMode="decimal" autoFocus />}</Campo>
        {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}
        <button className="boton principal bloque" type="submit" disabled={!isValid || isSubmitting}>{isSubmitting ? 'Guardando…' : 'Guardar'}</button>
      </form>
    </Hoja>
  )
}

// ---------------------------------------------------------------- perfil
const ACTIVIDADES = ['sedentaria', 'ligera', 'moderada', 'alta', 'muy-alta'] as const

const esquemaPerfil = z.object({
  nombre: z.string().trim().min(1, 'Escribe tu nombre').max(60, 'Máximo 60 caracteres'),
  sexo: z.enum(['h', 'm'], { error: 'Elige una opción' }),
  edad: numero('Escribe tu edad').pipe(z.number().int('Sin decimales').min(10, 'Mínimo 10 años').max(100, 'Máximo 100 años')),
  alturaCm: numero('Escribe tu altura').pipe(z.number().int('Sin decimales').min(100, 'Mínimo 100 cm').max(230, 'Máximo 230 cm')),
  pesoKg: kg('Escribe tu peso actual'),
  metaKg: kg('Escribe tu meta'),
  actividad: z.enum(ACTIVIDADES, { error: 'Elige tu actividad' }),
})

export function HojaPerfil({ perfil, alCerrar, alGuardar }: { perfil: Perfil; alCerrar: () => void; alGuardar: () => void }) {
  const aviso = usarAviso()
  const [errorGeneral, setErrorGeneral] = useState('')
  const texto = (v: number | null) => (v == null ? '' : String(v))
  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } =
    useForm<z.input<typeof esquemaPerfil>, unknown, z.output<typeof esquemaPerfil>>({
      resolver: zodResolver(esquemaPerfil), mode: 'onChange',
      defaultValues: {
        nombre: perfil.nombre ?? '', sexo: (perfil.sexo as 'h' | 'm') ?? 'h', edad: texto(perfil.edad), alturaCm: texto(perfil.alturaCm),
        pesoKg: texto(perfil.pesoKg), metaKg: texto(perfil.metaKg), actividad: (perfil.actividad as typeof ACTIVIDADES[number]) ?? 'moderada',
      },
    })

  const guardar = handleSubmit(async (d) => {
    try {
      await api.perfil.actualizar({ ...d, confirmado: true })
      await api.progreso.agregarPeso(hoyZona(), d.pesoKg)
      aviso('Perfil confirmado'); alGuardar()
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, ['nombre', 'sexo', 'edad', 'alturaCm', 'pesoKg', 'metaKg', 'actividad']))
    }
  })

  return (
    <Hoja titulo="Mi perfil" alCerrar={alCerrar}>
      <form onSubmit={guardar} noValidate>
        <div className="cuadricula-2">
          <Campo etiqueta="Nombre" error={errors.nombre}>{(p) => <input {...p} {...register('nombre')} />}</Campo>
          <Campo etiqueta="Sexo" error={errors.sexo}>
            {(p) => <select {...p} {...register('sexo')}><option value="h">Hombre</option><option value="m">Mujer</option></select>}
          </Campo>
        </div>
        <div className="cuadricula-2">
          <Campo etiqueta="Edad" error={errors.edad}>{(p) => <input {...p} {...register('edad')} inputMode="numeric" />}</Campo>
          <Campo etiqueta="Altura (cm)" error={errors.alturaCm}>{(p) => <input {...p} {...register('alturaCm')} inputMode="numeric" />}</Campo>
        </div>
        <div className="cuadricula-2">
          <Campo etiqueta="Peso actual (kg)" error={errors.pesoKg}>{(p) => <input {...p} {...register('pesoKg')} inputMode="decimal" />}</Campo>
          <Campo etiqueta="Meta (kg)" error={errors.metaKg}>{(p) => <input {...p} {...register('metaKg')} inputMode="decimal" />}</Campo>
        </div>
        <Campo etiqueta="Actividad" error={errors.actividad}>
          {(p) => <select {...p} {...register('actividad')}>{ACTIVIDADES.map((a) => <option key={a} value={a}>{a}</option>)}</select>}
        </Campo>
        {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}
        <button className="boton principal bloque" type="submit" disabled={!isValid || isSubmitting}>{isSubmitting ? 'Guardando…' : 'Guardar y confirmar'}</button>
      </form>
    </Hoja>
  )
}
