import { useState } from 'react'
import { api } from '../../conexion/rutas'
import type { Dia } from '../../conexion/tipos'
import { hoyZona, sumarDias, formatoLargo } from '../../utilidades/fechas'
import { Hoja } from '../../componentes/Hoja'
import { usarAviso } from '../../componentes/Aviso'

/** Mueve la rutina de un día a otra fecha de la semana. */
export function HojaMover({ programa, alCerrar, alMover }: {
  programa: Dia[]; alCerrar: () => void; alMover: () => void
}) {
  const aviso = usarAviso()
  const hoy = hoyZona()
  const fechas = Array.from({ length: 7 }, (_, i) => sumarDias(hoy, i))
  const [diaId, setDiaId] = useState(programa[0]?.diaId ?? 'lunes')
  const [fecha, setFecha] = useState(hoy)

  const mover = async () => {
    await api.entrenamiento.mover(fecha, diaId)
    aviso('Entrenamiento movido'); alMover()
  }

  return (
    <Hoja titulo="Mover un entrenamiento" alCerrar={alCerrar}>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div className="campo"><label>¿Qué rutina?</label>
          <select value={diaId} onChange={(e) => setDiaId(e.target.value)}>
            {programa.map((d) => <option key={d.diaId} value={d.diaId}>{d.nombre}</option>)}
          </select>
        </div>
        <div className="campo"><label>¿A qué día?</label>
          <select value={fecha} onChange={(e) => setFecha(e.target.value)}>
            {fechas.map((f) => <option key={f} value={f}>{formatoLargo(f)}</option>)}
          </select>
        </div>
        <button className="boton principal bloque" onClick={mover}>Mover aquí</button>
        <p className="texto-pequeno apagado" style={{ margin: 0 }}>Se actualizará también el recordatorio de entrenamiento de ese día.</p>
      </div>
    </Hoja>
  )
}
