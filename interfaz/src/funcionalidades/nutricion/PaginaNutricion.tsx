import { useEffect, useState, useCallback } from 'react'
import { api } from '../../conexion/rutas'
import type { RanuraComida, RegistroComida, Receta, ResumenNutricion, Perfil } from '../../conexion/tipos'
import { hoyZona, formatoLargo, ahoraHM } from '../../utilidades/fechas'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { Aparecer, Brillo, Iman, Numero, TarjetaLuz, Titulo } from '../../componentes/Animaciones'
import ClickSpark from '../../componentes/reactbits/ClickSpark/ClickSpark'
import { HojaManual } from './HojaManual'
import { HojaFoto } from './HojaFoto'

export function PaginaNutricion() {
  const aviso = usarAviso()
  const hoy = hoyZona()
  const [resumen, setResumen] = useState<ResumenNutricion | null>(null)
  const [registros, setRegistros] = useState<RegistroComida[]>([])
  const [ranuras, setRanuras] = useState<RanuraComida[]>([])
  const [recetas, setRecetas] = useState<Receta[]>([])
  const [perfil, setPerfil] = useState<Perfil | null>(null)
  const [hoja, setHoja] = useState<'manual' | 'foto' | null>(null)
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    const [r, reg, rn, rc, p] = await Promise.all([
      api.comidas.resumen(hoy), api.comidas.listar(hoy), api.comidas.ranuras(), api.recetas.listar(), api.perfil.obtener(),
    ])
    setResumen(r); setRegistros(reg); setRanuras(rn); setRecetas(rc); setPerfil(p); setCargando(false)
  }, [hoy])

  useEffect(() => { cargar().catch(() => setCargando(false)) }, [cargar])

  const recargarResumen = async () => {
    const [r, reg] = await Promise.all([api.comidas.resumen(hoy), api.comidas.listar(hoy)])
    setResumen(r); setRegistros(reg)
  }

  const quitar = async (id: number) => { await api.comidas.quitar(id); aviso('Comida eliminada'); recargarResumen() }

  const registrarReceta = async (receta: Receta) => {
    await api.comidas.agregar({
      fecha: hoy, claveRanura: ranuraSugerida(), nombre: receta.nombre, estimado: false, hora: ahoraHM(),
      items: receta.ingredientes.map((i) => ({ nombre: i.nombre, gramos: i.gramos })),
      kcal: receta.kcal, proteina: receta.proteina, carbohidratos: receta.carbohidratos, grasa: receta.grasa,
    })
    aviso('Receta registrada'); recargarResumen()
  }

  if (cargando) return <div className="centro"><span className="girar" /></div>

  const metaProteina = perfil?.proteinaMetaG ?? 0

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div><Brillo texto="Alimentación" /><Titulo texto="Nutrición" /></div>
      </div>

      <div className="estadisticas">
        <div className="estadistica"><div className="k"><span className="punto" />Hoy</div><div className="v"><Numero valor={resumen?.kcal ?? 0} /><small> kcal</small></div><div className="d">{perfil?.tdeeDeficit ? `de ~${perfil.tdeeDeficit}` : '—'}</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />Proteína</div><div className="v"><Numero valor={Math.round(resumen?.proteina ?? 0)} /><small> g</small></div><div className="d">meta ~{metaProteina} g</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />Grasa</div><div className="v"><Numero valor={Math.round(resumen?.grasa ?? 0)} /><small> g</small></div><div className="d">carb {Math.round(resumen?.carbohidratos ?? 0)} g</div></div>
      </div>

      <ClickSpark sparkColor={['#b7e63a', '#21613f']} sparkCount={10} sparkRadius={26} shape="star">
        <div className="acciones-grandes">
          <Iman><button className="boton principal" onClick={() => setHoja('foto')}><Icono nombre="camara" tamano={24} /><span>Escanear comida</span></button></Iman>
          <Iman><button className="boton" onClick={() => setHoja('manual')}><Icono nombre="mas" tamano={24} /><span>Registro manual</span></button></Iman>
        </div>
      </ClickSpark>

      <Aparecer><TarjetaLuz>
        <div className="tarjeta-cabecera"><div><h3>Registrado hoy</h3><div className="tarjeta-subtitulo">{formatoLargo(hoy)}</div></div></div>
        {registros.length ? registros.map((r) => (
          <div className="fila" key={r.id}>
            <div className="icono"><Icono nombre="nutricion" tamano={18} /></div>
            <div className="cuerpo">
              <div className="titulo">{r.nombre || 'Comida'}{r.estimado && <span className="etiqueta" style={{ marginLeft: 6 }}>estimación</span>}</div>
              <div className="meta tnum"><span>{r.kcal} kcal</span><span>P {Math.round(r.proteina)}</span><span>C {Math.round(r.carbohidratos)}</span><span>G {Math.round(r.grasa)}</span></div>
            </div>
            <button className="borrar" onClick={() => quitar(r.id)} aria-label="Eliminar"><Icono nombre="papelera" tamano={16} /></button>
          </div>
        )) : (
          <div className="vacio"><div className="icono-vacio"><Icono nombre="camara" tamano={24} /></div><p>Aún no registras comidas hoy. Toma una foto o añádela manualmente.</p></div>
        )}
      </TarjetaLuz></Aparecer>

      <Aparecer retraso={0.06}><TarjetaLuz>
        <div className="tarjeta-cabecera"><div><h3>Recetas ecuatorianas</h3><div className="tarjeta-subtitulo">Toca para registrar</div></div></div>
        {recetas.map((r) => (
          <div className="fila" key={r.id}>
            <div className="icono"><Icono nombre="nutricion" tamano={18} /></div>
            <div className="cuerpo"><div className="titulo">{r.nombre}</div><div className="meta tnum"><span>{r.kcal} kcal</span><span>P {Math.round(r.proteina)}</span><span>C {Math.round(r.carbohidratos)}</span><span>G {Math.round(r.grasa)}</span></div></div>
            <button className="boton pequeno" onClick={() => registrarReceta(r)}>Registrar</button>
          </div>
        ))}
      </TarjetaLuz></Aparecer>

      <div className="anuncio info">
        <Icono nombre="info" tamano={18} />
        <div>Educación basada en guías de la <b>OMS</b> y cálculos con valores de referencia de <b>USDA FoodData Central</b>. Los resultados son <b>estimaciones</b>. No sustituye a un profesional de nutrición.</div>
      </div>

      {hoja === 'manual' && <HojaManual ranuras={ranuras} claveInicial={ranuraSugerida()} alCerrar={() => setHoja(null)} alGuardar={() => { setHoja(null); recargarResumen() }} />}
      {hoja === 'foto' && <HojaFoto ranuras={ranuras} alCerrar={() => setHoja(null)} alGuardar={() => { setHoja(null); recargarResumen() }} />}
    </div>
  )
}

/** Sugiere la comida según la hora de Ecuador. */
export function ranuraSugerida(): string {
  const hora = Number(ahoraHM().slice(0, 2))
  if (hora < 10) return 'c1'
  if (hora < 12) return 'c2'
  if (hora < 15) return 'c3'
  if (hora < 18) return 'c4'
  return 'c5'
}
