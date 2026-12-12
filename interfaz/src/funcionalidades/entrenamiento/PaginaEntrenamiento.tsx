import { useEffect, useState, useCallback } from 'react'
import { api } from '../../conexion/rutas'
import type { Dia, Sesion } from '../../conexion/tipos'
import { hoyZona } from '../../utilidades/fechas'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { Aparecer, Brillo, Titulo, TarjetaLuz } from '../../componentes/Animaciones'
import ClickSpark from '../../componentes/reactbits/ClickSpark/ClickSpark'
import { motion } from 'motion/react'
import { TarjetaEjercicio } from './TarjetaEjercicio'
import { HojaMover } from './HojaMover'

const DIAS = [
  { id: 'lunes', etiqueta: 'Lunes' }, { id: 'martes', etiqueta: 'Martes' }, { id: 'miercoles', etiqueta: 'Miércoles' },
  { id: 'jueves', etiqueta: 'Jueves' }, { id: 'viernes', etiqueta: 'Viernes' },
]

export function PaginaEntrenamiento() {
  const aviso = usarAviso()
  const hoy = hoyZona()
  const [programa, setPrograma] = useState<Dia[]>([])
  const [sesion, setSesion] = useState<Sesion | null>(null)
  const [vista, setVista] = useState<string>('')
  const [moverAbierto, setMoverAbierto] = useState(false)
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    const [pr, se] = await Promise.all([api.entrenamiento.programa(), api.entrenamiento.sesion(hoy)])
    setPrograma(pr); setSesion(se)
    setVista((v) => v || se.diaId || 'lunes')
    setCargando(false)
  }, [hoy])

  useEffect(() => { cargar().catch(() => setCargando(false)) }, [cargar])

  if (cargando) return <div className="centro"><span className="girar" /></div>

  const diaHoy = sesion?.diaId ?? null
  const dia = programa.find((d) => d.diaId === vista)
  const esHoy = vista === diaHoy

  const alternarHecho = async () => {
    if (!dia) return
    const actualizada = await api.entrenamiento.alternarHecho(hoy, dia.diaId)
    setSesion(actualizada); aviso(actualizada.hecho ? '¡Sesión completada!' : 'Sesión desmarcada')
  }

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div><Brillo texto="Programa L–V" /><Titulo texto="Entreno" /></div>
        <button className="boton pequeno" onClick={() => setMoverAbierto(true)}><Icono nombre="mover" tamano={16} /> Mover</button>
      </div>

      <div className="fichas">
        {DIAS.map((d) => (
          <button key={d.id} className={`ficha ${d.id === vista ? 'seleccionado' : ''}`} onClick={() => setVista(d.id)}>
            {d.id === vista && <motion.span layoutId="dia-entreno" className="ficha-fondo" transition={{ type: 'spring', bounce: 0.2, duration: 0.45 }} />}
            <span className="ficha-texto">{d.etiqueta}{d.id === diaHoy ? ' ·hoy' : ''}</span>
          </button>
        ))}
      </div>

      {dia ? (
        <Aparecer key={dia.diaId} distancia={16}><TarjetaLuz>
          <div className="tarjeta-cabecera">
            <div><h3>{dia.nombre}</h3><div className="tarjeta-subtitulo">{dia.foco} · {dia.tipo === 'cardio' ? 'Cardio y core' : 'Fuerza'}</div></div>
            {esHoy && <span className="etiqueta">{sesion?.hecho ? 'Completado' : 'Hoy'}</span>}
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            {dia.ejercicios.map((e, indice) => (
              <TarjetaEjercicio key={e.claveEjercicio} ejercicio={e} indice={indice} fecha={hoy} diaId={dia.diaId}
                editable={esHoy} series={sesion?.seriesRegistradas[e.claveEjercicio] ?? []}
                anterior={sesion?.anterior[e.claveEjercicio] ?? []} alGuardar={setSesion} />
            ))}
          </div>
          {esHoy && (
            <ClickSpark sparkColor={['#b7e63a', '#174a33']} sparkCount={16} sparkRadius={40} shape="star" ring>
              <button className={`boton ${sesion?.hecho ? '' : 'principal'} bloque`} style={{ marginTop: 14 }} onClick={alternarHecho}>
                {sesion?.hecho ? '✓ Sesión completada — desmarcar' : 'Marcar sesión como completada'}
              </button>
            </ClickSpark>
          )}
          {!esHoy && (
            <div className="anuncio info" style={{ marginTop: 12 }}>
              <Icono nombre="info" tamano={18} />
              <div>Registras cargas el día que toca. {diaHoy ? <>Hoy toca <b>{programa.find((d) => d.diaId === diaHoy)?.nombre}</b>.</> : 'Hoy es día de descanso.'}</div>
            </div>
          )}
        </TarjetaLuz></Aparecer>
      ) : (
        <div className="tarjeta"><div className="vacio"><p>Día de descanso.</p></div></div>
      )}

      {moverAbierto && <HojaMover programa={programa} alCerrar={() => setMoverAbierto(false)} alMover={() => { setMoverAbierto(false); cargar() }} />}
    </div>
  )
}
