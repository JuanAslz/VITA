import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { api } from '../../conexion/rutas'
import type { Cita, Odontologo } from '../../conexion/tipos'
import { aplicarErroresServidor } from '../../utilidades/formularios'
import { Hoja } from '../../componentes/Hoja'
import { Campo } from '../../componentes/Campo'
import { CAMPOS_CITA, ESTADOS_CITA, esquemaCita, type EntradaCita, type SalidaCita } from './esquemaCita'

/** Formulario reactivo para crear (cita = null) o editar una cita. */
export function FormularioCita({ cita, codigoSugerido, odontologos, alCerrar, alGuardar }: {
  cita: Cita | null; codigoSugerido: string; odontologos: Odontologo[]
  alCerrar: () => void; alGuardar: (mensaje: string) => void
}) {
  const [errorGeneral, setErrorGeneral] = useState('')

  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } =
    useForm<EntradaCita, unknown, SalidaCita>({
      resolver: zodResolver(esquemaCita),
      mode: 'onChange', // valida mientras se escribe
      defaultValues: cita
        ? { ...cita, fechaHora: cita.fechaHora.slice(0, 16), duracionMin: String(cita.duracionMin), odontologoId: String(cita.odontologoId) }
        : { codigo: codigoSugerido, pacienteNombre: '', cedula: '', fechaHora: '', duracionMin: '30', estado: 'AGENDADA', odontologoId: '' },
    })

  // El choque de horario depende también del odontólogo y del estado: con deps, al cambiarlos
  // se vuelve a validar fechaHora y se quita el mensaje 409 anterior.
  const enviar = handleSubmit(async (datos) => {
    setErrorGeneral('')
    try {
      if (cita) await api.citas.actualizar(cita.id, datos)
      else await api.citas.crear(datos)
      alGuardar(cita ? `${datos.codigo} actualizada` : `${datos.codigo} creada`)
    } catch (e) {
      // 400 o 409 del servidor: cada mensaje va debajo de su campo; lo demás, arriba de los botones.
      setErrorGeneral(aplicarErroresServidor(e, setError, CAMPOS_CITA))
    }
  })

  return (
    <Hoja titulo={cita ? `Editar ${cita.codigo}` : 'Nueva cita'} alCerrar={alCerrar}>
      <form onSubmit={enviar} noValidate>
        <div className="cuadricula-2">
          <Campo etiqueta="Código" error={errors.codigo} ayuda="Formato CIT-0001">
            {(p) => <input {...p} {...register('codigo')} autoComplete="off" className="mono" />}
          </Campo>
          <Campo etiqueta="Estado" error={errors.estado}>
            {(p) => (
              <select {...p} {...register('estado', { deps: ['fechaHora'] })}>
                {ESTADOS_CITA.map((e) => <option key={e} value={e}>{e}</option>)}
              </select>
            )}
          </Campo>
        </div>

        <Campo etiqueta="Paciente" error={errors.pacienteNombre}>
          {(p) => <input {...p} {...register('pacienteNombre')} autoComplete="off" placeholder="Nombre y apellido" />}
        </Campo>
        <Campo etiqueta="Cédula" error={errors.cedula}>
          {(p) => <input {...p} {...register('cedula')} autoComplete="off" inputMode="numeric" maxLength={10} placeholder="10 dígitos" />}
        </Campo>

        <Campo etiqueta="Odontólogo" error={errors.odontologoId}>
          {(p) => (
            <select {...p} {...register('odontologoId', { deps: ['fechaHora'] })}>
              <option value="">Elige…</option>
              {odontologos.map((o) => <option key={o.id} value={o.id}>{o.nombre} · ${o.valorConsulta.toFixed(2)}</option>)}
            </select>
          )}
        </Campo>

        <div className="cuadricula-2">
          <Campo etiqueta="Fecha y hora" error={errors.fechaHora}>
            {(p) => <input {...p} {...register('fechaHora')} type="datetime-local" />}
          </Campo>
          <Campo etiqueta="Duración (min)" error={errors.duracionMin} ayuda="Entre 15 y 120">
            {(p) => <input {...p} {...register('duracionMin')} inputMode="numeric" />}
          </Campo>
        </div>

        {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}

        <div className="botones-fila">
          <button type="button" className="boton" onClick={alCerrar}>Cancelar</button>
          <button type="submit" className="boton principal" style={{ flex: 1 }} disabled={!isValid || isSubmitting}>
            {isSubmitting ? 'Guardando…' : 'Guardar'}
          </button>
        </div>
      </form>
    </Hoja>
  )
}
