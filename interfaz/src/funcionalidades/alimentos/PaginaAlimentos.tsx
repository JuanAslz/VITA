import { useCallback, useEffect, useState } from 'react'
import { AnimatePresence, motion } from 'motion/react'
import { api } from '../../conexion/rutas'
import type { Alimento, Categoria } from '../../conexion/tipos'
import { ErrorApi } from '../../conexion/cliente'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { Brillo, Descifrar, Iman, Numero, Titulo } from '../../componentes/Animaciones'
import GlareHover from '../../componentes/reactbits/GlareHover/GlareHover'
import { HojaAlimento } from './HojaAlimento'

const TAMANO = 8

/** CRUD completo del catálogo de alimentos (entidad principal) con su categoría (tabla relacionada). */
export function PaginaAlimentos() {
  const aviso = usarAviso()
  const [categorias, setCategorias] = useState<Categoria[]>([])
  const [lista, setLista] = useState<Alimento[]>([])
  const [total, setTotal] = useState(0)
  const [busqueda, setBusqueda] = useState('')
  const [categoriaId, setCategoriaId] = useState<number | null>(null)
  const [pagina, setPagina] = useState(0)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [editando, setEditando] = useState<Alimento | null | 'nuevo'>(null)
  const [confirmar, setConfirmar] = useState<number | null>(null)

  const cargar = useCallback(async () => {
    setError('')
    try {
      const r = await api.alimentos.listar({ busqueda, categoriaId, pagina, tamano: TAMANO })
      setLista(r.contenido); setTotal(r.total)
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setCargando(false)
    }
  }, [busqueda, categoriaId, pagina])

  useEffect(() => { api.categorias.listar().then(setCategorias).catch(() => {}) }, [])
  useEffect(() => {
    const t = setTimeout(cargar, busqueda ? 220 : 0)
    return () => clearTimeout(t)
  }, [cargar, busqueda])

  const eliminar = async (a: Alimento) => {
    try {
      await api.alimentos.eliminar(a.id)
      aviso(`${a.nombre} eliminado`)
      setConfirmar(null)
      if (lista.length === 1 && pagina > 0) setPagina(pagina - 1); else cargar()
    } catch (e) {
      aviso(e instanceof ErrorApi ? e.message : 'No se pudo eliminar')
      setConfirmar(null)
    }
  }

  const paginas = Math.max(1, Math.ceil(total / TAMANO))
  const deNutriRed = lista.filter((a) => a.origen === 'NUTRIRED').length
  const siguienteCodigo = `ALI-${String(Math.floor(100 + Math.random() * 899)).padStart(3, '0')}`

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div><Brillo texto="Catálogo" /><Titulo texto="Alimentos" /></div>
        <Iman>
          <button className="boton principal pequeno" onClick={() => setEditando('nuevo')}>
            <Icono nombre="mas" tamano={16} /> Nuevo
          </button>
        </Iman>
      </div>

      <div className="estadisticas">
        <div className="estadistica"><div className="k"><span className="punto" />En catálogo</div><div className="v"><Numero valor={total} /></div><div className="d">con este filtro</div></div>
        <div className="estadistica"><div className="k"><span className="punto" />Categorías</div><div className="v"><Numero valor={categorias.length} /></div><div className="d">tabla relacionada</div></div>
        <div className="estadistica"><div className="k"><span className="punto naranja" />NutriRed</div><div className="v"><Numero valor={deNutriRed} /></div><div className="d">en esta página</div></div>
      </div>

      <div className="tarjeta filtros">
        <div className="buscador">
          <Icono nombre="buscar" tamano={18} />
          <input value={busqueda} onChange={(e) => { setBusqueda(e.target.value); setPagina(0) }}
            placeholder="Buscar por nombre o código…" aria-label="Buscar alimento" />
          {busqueda && <button className="borrar" onClick={() => { setBusqueda(''); setPagina(0) }} aria-label="Limpiar búsqueda"><Icono nombre="cerrar" tamano={14} /></button>}
        </div>
        <div className="fichas desplazable" role="group" aria-label="Filtrar por categoría">
          <button className={`ficha ${categoriaId === null ? 'seleccionado' : ''}`} onClick={() => { setCategoriaId(null); setPagina(0) }}>Todas</button>
          {categorias.map((c) => (
            <button key={c.id} className={`ficha ${categoriaId === c.id ? 'seleccionado' : ''}`}
              onClick={() => { setCategoriaId(c.id); setPagina(0) }}>{c.nombre}</button>
          ))}
        </div>
      </div>

      {error && <div className="acceso-error" role="alert">{error}</div>}

      <div className="tarjeta lista-alimentos">
        {cargando ? <div className="centro"><span className="girar" /></div> : lista.length === 0 ? (
          <div className="vacio">
            <div className="icono-vacio"><Icono nombre="nutricion" tamano={24} /></div>
            <p>{busqueda || categoriaId ? 'Ningún alimento coincide con el filtro.' : 'El catálogo está vacío. Crea el primero.'}</p>
          </div>
        ) : (
          <motion.ul className="lista-limpia" layout>
            <AnimatePresence initial={false}>
              {lista.map((a, i) => (
                <motion.li key={a.id} layout className="fila alimento-fila"
                  initial={{ opacity: 0, y: 12, filter: 'blur(4px)' }} animate={{ opacity: 1, y: 0, filter: 'blur(0px)' }}
                  exit={{ opacity: 0, x: -30, transition: { duration: 0.2 } }} transition={{ delay: i * 0.035, duration: 0.3 }}>
                  <div className={`icono ${a.origen === 'NUTRIRED' ? 'externo' : ''}`}>{a.categoriaNombre.slice(0, 2)}</div>
                  <div className="cuerpo">
                    <div className="titulo">{a.nombre}</div>
                    <div className="meta tnum">
                      <Descifrar texto={a.codigo} className="mono" />
                      <span>{a.categoriaNombre}</span>
                      <span>{Number(a.kcal)} kcal</span>
                      <span>P {Number(a.proteina)} · C {Number(a.carbohidratos)} · G {Number(a.grasa)}</span>
                      <span>${Number(a.precioReferencial).toFixed(2)}/kg</span>
                      {a.origen === 'NUTRIRED' && <span className="sello-externo">NutriRed</span>}
                    </div>
                  </div>
                  <AnimatePresence mode="wait" initial={false}>
                    {confirmar === a.id ? (
                      <motion.div key="confirmar" className="confirmar" initial={{ opacity: 0, scale: 0.9 }} animate={{ opacity: 1, scale: 1 }} exit={{ opacity: 0, scale: 0.9 }}>
                        <span className="texto-pequeno">¿Eliminar?</span>
                        <button className="boton pequeno peligro" onClick={() => eliminar(a)}>Sí</button>
                        <button className="boton pequeno" onClick={() => setConfirmar(null)}>No</button>
                      </motion.div>
                    ) : (
                      <motion.div key="acciones" className="acciones-fila" initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }}>
                        <button className="borrar" onClick={() => setEditando(a)} aria-label={`Editar ${a.nombre}`}><Icono nombre="editar" tamano={16} /></button>
                        <button className="borrar" onClick={() => setConfirmar(a.id)} aria-label={`Eliminar ${a.nombre}`}><Icono nombre="papelera" tamano={16} /></button>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </motion.li>
              ))}
            </AnimatePresence>
          </motion.ul>
        )}

        {paginas > 1 && (
          <div className="paginacion">
            <button className="boton pequeno" disabled={pagina === 0} onClick={() => setPagina(pagina - 1)}>Anterior</button>
            <span className="texto-pequeno apagado tnum">Página {pagina + 1} de {paginas}</span>
            <button className="boton pequeno" disabled={pagina + 1 >= paginas} onClick={() => setPagina(pagina + 1)}>Siguiente</button>
          </div>
        )}
      </div>

      <GlareHover width="100%" height="auto" background="var(--verde)" borderRadius="18px" borderColor="var(--verde-3)"
        glareColor="#b7e63a" glareOpacity={0.35} glareAngle={-30} glareSize={260} className="tarjeta-integracion">
        <div className="integracion">
          <Icono nombre="enlace" tamano={22} />
          <div>
            <b>Integración NutriRed (SOAP)</b>
            <p>Los alimentos con el sello <span className="sello-externo">NutriRed</span> llegaron desde el sistema externo por el servicio SOAP <code>registrarAlimento</code>.</p>
          </div>
        </div>
      </GlareHover>

      {editando && (
        <HojaAlimento alimento={editando === 'nuevo' ? null : editando} categorias={categorias} sugerirCodigo={siguienteCodigo}
          alCerrar={() => setEditando(null)} alGuardar={() => { setEditando(null); cargar() }} />
      )}
    </div>
  )
}
