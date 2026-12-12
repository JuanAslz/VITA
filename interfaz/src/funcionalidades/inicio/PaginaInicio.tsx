import { useEffect, useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../../conexion/rutas'
import type { Perfil, AguaDia, RanuraComida, RegistroComida, Sesion, Dia } from '../../conexion/tipos'
import { hoyZona, diaSemana, ahoraHM, formatoCorto, saludo } from '../../utilidades/fechas'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { Aparecer, Brillo, Iman, Numero, Saludo, TarjetaLuz } from '../../componentes/Animaciones'
import ClickSpark from '../../componentes/reactbits/ClickSpark/ClickSpark'
import GradientText from '../../componentes/reactbits/GradientText/GradientText'

const RAPIDOS = [200, 250, 500]

export function PaginaInicio() {
  const navegar = useNavigate()
  const aviso = usarAviso()
  const hoy = hoyZona()
  const [perfil, setPerfil] = useState<Perfil | null>(null)
  const [agua, setAgua] = useState<AguaDia | null>(null)
  const [ranuras, setRanuras] = useState<RanuraComida[]>([])
  const [comidas, setComidas] = useState<RegistroComida[]>([])
  const [sesion, setSesion] = useState<Sesion | null>(null)
  const [programa, setPrograma] = useState<Dia[]>([])
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    const [p, a, r, c, s, pr] = await Promise.all([
      api.perfil.obtener(), api.agua.dia(hoy), api.comidas.ranuras(),
      api.comidas.listar(hoy), api.entrenamiento.sesion(hoy), api.entrenamiento.programa(),
    ])
    setPerfil(p); setAgua(a); setRanuras(r); setComidas(c); setSesion(s); setPrograma(pr)
    setCargando(false)
  }, [hoy])

  useEffect(() => { cargar().catch(() => setCargando(false)) }, [cargar])

  const agregarAgua = async (ml: number) => {
    const nueva = await api.agua.agregar(hoy, ml, ahoraHM())
    setAgua(nueva); aviso(`+${ml} ml de agua`)
  }

  if (cargando) return <div className="centro"><span className="girar" /></div>

  const meta = perfil?.metaAguaMl ?? 2500
  const total = agua?.totalMl ?? 0
  const porcentaje = Math.min(100, Math.round((total / meta) * 100))
  const rutina = programa.find((d) => d.diaId === sesion?.diaId)
  const kcal = comidas.reduce((s, m) => s + m.kcal, 0)

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div>
          <Brillo texto={`${diaSemana(hoy)} · ${formatoCorto(hoy)}`} />
          <Saludo texto={`${saludo()}${perfil?.nombre ? `, ${perfil.nombre}` : ''}`} />
        </div>
      </div>

      {perfil && !perfil.confirmado && (
        <div className="anuncio">
          <Icono nombre="info" tamano={18} />
          <div>Confirma tu <b>peso actual</b> y tu <b>meta</b> para empezar.{' '}
            <button className="boton pequeno lima" style={{ marginTop: 8 }} onClick={() => navegar('/progreso')}>Ir a confirmar</button>
          </div>
        </div>
      )}

      <div className="estadisticas">
        <div className="estadistica"><div className="k"><span className="punto" />Calorías</div><div className="v"><Numero valor={kcal} /></div><div className="d">{perfil?.tdeeDeficit ? `meta ${perfil.tdeeDeficit}` : 'hoy'}</div></div>
        <div className="estadistica"><div className="k"><span className="punto agua" />Agua</div><div className="v"><Numero valor={total} /><small> ml</small></div><div className="d">{porcentaje}% de la meta</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />Comidas</div><div className="v"><Numero valor={new Set(comidas.map((c) => c.claveRanura)).size} /><small> /{ranuras.length}</small></div><div className="d">registradas</div></div>
      </div>

      <ClickSpark sparkColor={['#3b8fc7', '#b7e63a']} sparkCount={12} sparkRadius={28} shape="dot">
        <div className="acciones-grandes">
          <Iman><button className="boton lima" onClick={() => agregarAgua(250)}><Icono nombre="agua" tamano={24} /><span>Registrar agua</span></button></Iman>
          <Iman><button className="boton principal" onClick={() => navegar('/nutricion')}><Icono nombre="camara" tamano={24} /><span>Escanear comida</span></button></Iman>
        </div>
      </ClickSpark>

      <Aparecer><TarjetaLuz>
        <div className="tarjeta-cabecera">
          <div><h3><GradientText colors={['#174a33', '#7fb800', '#21613f']} animationSpeed={6}>Rutina de hoy</GradientText></h3><div className="tarjeta-subtitulo">{rutina ? `${rutina.nombre} · ${rutina.foco}` : 'Descanso'}</div></div>
          {rutina && <span className="etiqueta">{sesion?.hecho ? 'Hecho' : 'Pendiente'}</span>}
        </div>
        {rutina ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 7 }}>
            {rutina.ejercicios.map((e) => (
              <div key={e.claveEjercicio} style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                <span style={{ width: 7, height: 7, borderRadius: '50%', background: 'var(--lima-2)', flex: 'none' }} />
                <span style={{ fontSize: 13.5, flex: 1 }}>{e.nombre}</span>
                <span className="texto-pequeno apagado tnum">{e.series}×{e.reps}</span>
              </div>
            ))}
            <button className="boton principal bloque" style={{ marginTop: 10 }} onClick={() => navegar('/entrenamiento')}>Ver y registrar entreno</button>
          </div>
        ) : (
          <div className="vacio"><p>Hoy toca descansar o movilidad suave. Aprovecha para recuperar.</p></div>
        )}
      </TarjetaLuz></Aparecer>

      <Aparecer retraso={0.05}><TarjetaLuz>
        <div className="tarjeta-cabecera"><div><h3>Agua</h3><div className="tarjeta-subtitulo tnum">{total} / {meta} ml</div></div><span className="etiqueta">{porcentaje}%</span></div>
        <div className="barra agua"><i style={{ width: `${porcentaje}%` }} /></div>
        <div className="botones-fila" style={{ marginTop: 12 }}>
          {RAPIDOS.map((ml) => <button key={ml} className="boton pequeno" onClick={() => agregarAgua(ml)}>+{ml} ml</button>)}
        </div>
      </TarjetaLuz></Aparecer>

      <Aparecer retraso={0.1}><TarjetaLuz>
        <div className="tarjeta-cabecera">
          <div><h3>Comidas de hoy</h3><div className="tarjeta-subtitulo tnum">{kcal} kcal{perfil?.tdeeDeficit ? ` · meta ${perfil.tdeeDeficit}` : ''}</div></div>
        </div>
        {ranuras.map((c) => {
          const registros = comidas.filter((m) => m.claveRanura === c.claveRanura)
          const hecha = registros.length > 0
          const kcalComida = registros.reduce((s, m) => s + m.kcal, 0)
          return (
            <div className="fila" key={c.claveRanura}>
              <div className="icono" style={{ opacity: hecha ? 1 : 0.5 }}><Icono nombre="nutricion" tamano={18} /></div>
              <div className="cuerpo">
                <div className="titulo">{c.nombre} <span className="texto-pequeno apagado">{c.hora}</span></div>
                <div className="meta">{hecha ? <span className="tnum">{kcalComida} kcal</span> : <span>Sin registrar</span>}</div>
              </div>
              <button className="boton pequeno" onClick={() => navegar('/nutricion')}>{hecha ? '+ más' : 'Registrar'}</button>
            </div>
          )
        })}
      </TarjetaLuz></Aparecer>
    </div>
  )
}
