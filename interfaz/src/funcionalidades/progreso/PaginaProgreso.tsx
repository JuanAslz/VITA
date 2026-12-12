import { useEffect, useState, useCallback } from 'react'
import { api } from '../../conexion/rutas'
import type { Perfil, ResumenProgreso } from '../../conexion/tipos'
import { formatoCorto } from '../../utilidades/fechas'
import { Icono } from '../../componentes/Icono'
import { Aparecer, Brillo, Iman, Numero, TarjetaLuz, Titulo } from '../../componentes/Animaciones'
import { GraficoPeso } from './GraficoPeso'
import { HojaPeso, HojaPerfil } from './Hojas'

export function PaginaProgreso() {
  const [resumen, setResumen] = useState<ResumenProgreso | null>(null)
  const [perfil, setPerfil] = useState<Perfil | null>(null)
  const [hoja, setHoja] = useState<'peso' | 'perfil' | null>(null)
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    const [r, p] = await Promise.all([api.progreso.resumen(), api.perfil.obtener()])
    setResumen(r); setPerfil(p); setCargando(false)
  }, [])

  useEffect(() => { cargar().catch(() => setCargando(false)) }, [cargar])

  if (cargando || !resumen) return <div className="centro"><span className="girar" /></div>

  const pesos = resumen.pesos
  const redondear = (v: number) => Math.round(v * 10) / 10

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div><Brillo texto="Tu evolución" /><Titulo texto="Progreso" /></div>
        <Iman><button className="boton pequeno principal" onClick={() => setHoja('peso')}><Icono nombre="mas" tamano={16} /> Peso</button></Iman>
      </div>

      {perfil && !perfil.confirmado && (
        <Aparecer>
          <div className="anuncio"><Icono nombre="info" tamano={18} /><div>Confirma tu <b>peso actual</b> y tu <b>meta</b> para personalizar los cálculos.{' '}
            <button className="boton pequeno lima" style={{ marginTop: 8 }} onClick={() => setHoja('perfil')}>Confirmar datos</button></div></div>
        </Aparecer>
      )}

      <div className="estadisticas">
        <div className="estadistica"><div className="k"><span className="punto" />Actual</div>
          <div className="v">{resumen.kgActual != null ? <Numero valor={redondear(resumen.kgActual)} decimales={1} /> : '—'}<small> kg</small></div>
          <div className="d">{resumen.fechaActual ? formatoCorto(resumen.fechaActual) : 'sin datos'}</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />A la meta</div>
          <div className="v">{resumen.aLaMeta != null ? <Numero valor={Math.abs(resumen.aLaMeta)} decimales={1} /> : '—'}<small>{resumen.aLaMeta != null ? ' kg' : ''}</small></div>
          <div className="d">meta {resumen.metaKg ?? '—'} kg</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />Sesiones</div>
          <div className="v"><Numero valor={resumen.sesionesUltimas4Semanas} /></div><div className="d">últimas 4 sem</div></div>
      </div>

      <Aparecer>
        <TarjetaLuz>
          <div className="tarjeta-cabecera"><div><h3>Tendencia de peso</h3><div className="tarjeta-subtitulo">{pesos.length ? `${pesos.length} registros` : 'Registra tu peso'}</div></div></div>
          {pesos.length >= 2 ? <GraficoPeso pesos={pesos} meta={resumen.metaKg} /> : (
            <div className="vacio"><div className="icono-vacio"><Icono nombre="progreso" tamano={24} /></div><p>Registra tu peso al menos dos veces para ver tu tendencia.</p></div>
          )}
        </TarjetaLuz>
      </Aparecer>

      <Aparecer retraso={0.08}>
        <TarjetaLuz>
          <div className="tarjeta-cabecera"><div><h3>Evolución de cargas</h3><div className="tarjeta-subtitulo">Peso máximo por sesión</div></div></div>
          {resumen.cargas.length ? resumen.cargas.slice(0, 8).map((c) => {
            const primera = c.puntos[0]?.kgMaximo ?? 0, ultima = c.puntos[c.puntos.length - 1]?.kgMaximo ?? 0
            return (
              <div className="fila" key={c.claveEjercicio}>
                <div className="cuerpo"><div className="titulo">{c.nombre}</div>
                  <div className="meta tnum"><span>{primera} → {ultima} kg</span>{ultima > primera && <span style={{ color: 'var(--correcto)' }}>+{redondear(ultima - primera)} kg</span>}</div>
                </div>
              </div>
            )
          }) : <div className="vacio"><p>Cuando registres series en Entreno, verás aquí cómo suben tus cargas.</p></div>}
        </TarjetaLuz>
      </Aparecer>

      <button className="boton bloque" onClick={() => setHoja('perfil')}><Icono nombre="editar" tamano={16} /> Editar perfil y meta</button>

      {hoja === 'peso' && <HojaPeso ultimoKg={resumen.kgActual ?? perfil?.pesoKg ?? null} alCerrar={() => setHoja(null)} alGuardar={() => { setHoja(null); cargar() }} />}
      {hoja === 'perfil' && perfil && <HojaPerfil perfil={perfil} alCerrar={() => setHoja(null)} alGuardar={() => { setHoja(null); cargar() }} />}
    </div>
  )
}
