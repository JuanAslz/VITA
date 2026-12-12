import { useEffect, useRef, useState } from 'react'
import { api } from '../../conexion/rutas'
import type { Ejercicio, Serie, Sesion } from '../../conexion/tipos'
import { Icono } from '../../componentes/Icono'

/** Tarjeta de un ejercicio: técnica, sustituciones, sesión anterior y registro de series. */
export function TarjetaEjercicio({ ejercicio, indice, fecha, diaId, editable, series, anterior, alGuardar }: {
  ejercicio: Ejercicio; indice: number; fecha: string; diaId: string; editable: boolean
  series: Serie[]; anterior: Serie[]; alGuardar: (s: Sesion) => void
}) {
  const [locales, setLocales] = useState<Serie[]>(series)
  const temporizador = useRef<number | undefined>(undefined)

  // sincroniza cuando llegan series nuevas (por ejemplo al cambiar de día)
  useEffect(() => { setLocales(series) }, [series])

  const guardar = (siguientes: Serie[]) => {
    window.clearTimeout(temporizador.current)
    temporizador.current = window.setTimeout(async () => {
      try { alGuardar(await api.entrenamiento.guardarSeries(fecha, diaId, ejercicio.claveEjercicio, siguientes)) } catch { /* sin conexión */ }
    }, 500)
  }

  const actualizar = (siguientes: Serie[]) => { setLocales(siguientes); guardar(siguientes) }

  return (
    <details className="ejercicio">
      <summary>
        <span className="ejercicio-numero">{indice + 1}</span>
        <span className="ejercicio-titulo">{ejercicio.nombre}<div className="ejercicio-meta">{ejercicio.grupo} · {ejercicio.series}×{ejercicio.reps}</div></span>
        <Icono nombre="flecha" tamano={16} />
      </summary>
      <div className="ejercicio-cuerpo">
        <div className="ejercicio-fila">
          <span className="pastilla"><b>Series</b> {ejercicio.series}</span>
          <span className="pastilla"><b>Reps</b> {ejercicio.reps}</span>
          <span className="pastilla"><b>Descanso</b> {ejercicio.descanso}</span>
        </div>
        <div className="tecnica"><b>Técnica.</b> {ejercicio.tecnica}</div>
        <div className="subs"><b>Sustituciones:</b> {ejercicio.sustituciones.join(' · ')}</div>
        <div className="subs"><b>En casa:</b> {ejercicio.casa}</div>
        {anterior.length > 0 && (
          <div className="caja-anterior">Sesión anterior: {anterior.map((s) => `${s.kg ?? '—'}kg×${s.reps ?? '—'}`).join(', ')}</div>
        )}
        {editable && (
          <div>
            <div className="texto-pequeno apagado" style={{ marginBottom: 5 }}>Registra tus series de hoy:</div>
            {locales.map((s, numero) => (
              <div className="linea-registro" key={numero} style={{ marginBottom: 6 }}>
                <span className="texto-pequeno apagado">Serie {numero + 1}</span>
                <input type="number" inputMode="decimal" placeholder="kg" value={s.kg ?? ''}
                  onChange={(e) => actualizar(locales.map((x, i) => i === numero ? { ...x, kg: e.target.value === '' ? null : Number(e.target.value) } : x))} />
                <span className="apagado">kg ×</span>
                <input type="number" inputMode="numeric" placeholder="reps" value={s.reps ?? ''}
                  onChange={(e) => actualizar(locales.map((x, i) => i === numero ? { ...x, reps: e.target.value === '' ? null : Number(e.target.value) } : x))} />
                <button className="borrar" onClick={() => actualizar(locales.filter((_, i) => i !== numero))}><Icono nombre="papelera" tamano={15} /></button>
              </div>
            ))}
            <button className="boton pequeno" style={{ marginTop: 6 }}
              onClick={() => actualizar([...locales, { serie: locales.length + 1, kg: null, reps: null }])}>+ Añadir serie</button>
          </div>
        )}
      </div>
    </details>
  )
}
