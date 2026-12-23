import { useCallback, useEffect, useState } from 'react'
import { api } from '../../conexion/rutas'
import type { Cita, Odontologo } from '../../conexion/tipos'
import { Brillo, Titulo } from '../../componentes/Animaciones'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { FormularioCita } from './FormularioCita'
import './citas.css'

const formatoFecha = new Intl.DateTimeFormat('es-EC', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit', hour12: false })

/** Siguiente código libre: el mayor de la lista más uno (CIT-0006 si el último es CIT-0005). */
function siguienteCodigo(citas: Cita[]): string {
  const mayor = Math.max(0, ...citas.map((c) => Number(c.codigo.slice(4))))
  return `CIT-${String(mayor + 1).padStart(4, '0')}`
}

/** Módulo de citas: listado con el odontólogo relacionado, crear, editar y eliminar. */
export function PaginaCitas() {
  const aviso = usarAviso()
  const [citas, setCitas] = useState<Cita[]>([])
  const [odontologos, setOdontologos] = useState<Odontologo[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [formulario, setFormulario] = useState<Cita | 'nueva' | null>(null)
  const [porEliminar, setPorEliminar] = useState<number | null>(null)

  const cargar = useCallback(async () => {
    try {
      const [listaCitas, listaOdontologos] = await Promise.all([api.citas.listar(), api.odontologos.listar()])
      setCitas(listaCitas)
      setOdontologos(listaOdontologos)
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => { cargar() }, [cargar])

  const eliminar = async (cita: Cita) => {
    setError('')
    setPorEliminar(null)
    try {
      await api.citas.eliminar(cita.id)
      aviso(`${cita.codigo} eliminada`)
      await cargar()
    } catch (e) {
      // El botón lo ven todos; quien decide es el servidor: responde 403 si el rol no es ADMIN.
      setError((e as Error).message)
    }
  }

  const alGuardar = (mensaje: string) => {
    setFormulario(null)
    setError('')
    aviso(mensaje)
    cargar()
  }

  return (
    <div className="vista">
      <div className="vista-cabecera">
        <div><Brillo texto="Consultorio odontológico" /><Titulo texto="Citas" /></div>
        <button className="boton principal pequeno" onClick={() => setFormulario('nueva')} disabled={cargando}>
          <Icono nombre="mas" tamano={16} /> Nueva
        </button>
      </div>

      {error && <div className="acceso-error" role="alert">{error}</div>}

      <div className="tarjeta">
        {cargando ? <div className="centro"><span className="girar" /></div> : citas.length === 0 ? (
          <div className="vacio"><p>No hay citas. Crea la primera con el botón Nueva.</p></div>
        ) : (
          <ul className="lista-limpia">
            {citas.map((c) => (
              <li key={c.id} className="fila">
                <div className="cuerpo">
                  <div className="titulo">{c.pacienteNombre}</div>
                  <div className="cita-odontologo">{c.odontologoNombre}</div>
                  <div className="meta tnum">
                    <span className="mono">{c.codigo}</span>
                    <span>{formatoFecha.format(new Date(c.fechaHora))}</span>
                    <span>{c.duracionMin} min</span>
                    <span>CI {c.cedula}</span>
                  </div>
                </div>
                {porEliminar === c.id ? (
                  <div className="confirmar">
                    <span className="texto-pequeno">¿Eliminar?</span>
                    <button className="boton pequeno peligro" onClick={() => eliminar(c)}>Sí</button>
                    <button className="boton pequeno" onClick={() => setPorEliminar(null)}>No</button>
                  </div>
                ) : (
                  <div className="acciones-fila">
                    <span className={`cita-estado ${c.estado.toLowerCase()}`}>{c.estado}</span>
                    <button className="borrar" onClick={() => setFormulario(c)} aria-label={`Editar ${c.codigo}`}><Icono nombre="editar" tamano={16} /></button>
                    <button className="borrar" onClick={() => setPorEliminar(c.id)} aria-label={`Eliminar ${c.codigo}`}><Icono nombre="papelera" tamano={16} /></button>
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>

      {formulario && (
        <FormularioCita cita={formulario === 'nueva' ? null : formulario} codigoSugerido={siguienteCodigo(citas)}
          odontologos={odontologos} alCerrar={() => setFormulario(null)} alGuardar={alGuardar} />
      )}
    </div>
  )
}
