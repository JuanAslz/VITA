import { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { AnimatePresence, motion } from 'motion/react'
import { Icono } from '../componentes/Icono'
import { cerrarSesion, obtenerSesion } from '../conexion/cliente'
import GradientText from '../componentes/reactbits/GradientText/GradientText'
import Dock from '../componentes/reactbits/Dock/Dock'

const PESTANAS = [
  { ruta: '/', icono: 'inicio', etiqueta: 'Inicio', subtitulo: 'Tu día de hoy' },
  { ruta: '/nutricion', icono: 'nutricion', etiqueta: 'Nutrición', subtitulo: 'Alimentación' },
  { ruta: '/alimentos', icono: 'catalogo', etiqueta: 'Alimentos', subtitulo: 'Catálogo' },
  { ruta: '/entrenamiento', icono: 'entrenamiento', etiqueta: 'Entreno', subtitulo: 'Lunes a viernes' },
  { ruta: '/progreso', icono: 'progreso', etiqueta: 'Progreso', subtitulo: 'Tu evolución' },
  { ruta: '/citas', icono: 'cita', etiqueta: 'Citas', subtitulo: 'Consultorio odontológico' },
]

/** En pantallas anchas la navegación es un Dock con magnificación; en el teléfono, la barra inferior. */
function usarPantallaAncha() {
  const consulta = '(min-width: 900px) and (hover: hover)'
  const [ancha, setAncha] = useState(() => window.matchMedia(consulta).matches)
  useEffect(() => {
    const mq = window.matchMedia(consulta)
    const cambiar = () => setAncha(mq.matches)
    mq.addEventListener('change', cambiar)
    return () => mq.removeEventListener('change', cambiar)
  }, [])
  return ancha
}

export function Disposicion() {
  const ubicacion = useLocation()
  const navegar = useNavigate()
  const ancha = usarPantallaAncha()
  const actual = PESTANAS.find((p) => p.ruta === ubicacion.pathname) ?? PESTANAS[0]
  const sesion = obtenerSesion()
  const salir = () => { cerrarSesion(); window.location.reload() }

  return (
    <div className={`aplicacion ${ancha ? 'con-dock' : ''}`}>
      <header className="cabecera">
        <div className="cabecera-interior">
          <motion.span className="logo" whileHover={{ rotate: -8, scale: 1.08 }} whileTap={{ scale: 0.92 }}>V</motion.span>
          <span>
            <GradientText colors={['#ffffff', '#b7e63a', '#ffffff']} animationSpeed={7} className="cabecera-marca">VITA</GradientText>
            <AnimatePresence mode="wait" initial={false}>
              <motion.div key={actual.subtitulo} className="cabecera-subtitulo"
                initial={{ opacity: 0, y: 6 }} animate={{ opacity: 0.82, y: 0 }} exit={{ opacity: 0, y: -6 }} transition={{ duration: 0.2 }}>
                {actual.subtitulo}
              </motion.div>
            </AnimatePresence>
          </span>
          <span className="cabecera-derecha">
            {sesion?.nombre && <span className="cabecera-usuario">{sesion.nombre}</span>}
            <span className="punto-red" title="Sesión activa" />
            <button className="cabecera-icono cabecera-salir" onClick={salir}>Salir</button>
          </span>
        </div>
      </header>

      <main>
        <motion.div key={ubicacion.pathname} initial={{ opacity: 0.4, y: 12 }} animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, ease: [0.22, 1, 0.36, 1] }}>
          <Outlet />
        </motion.div>
      </main>

      {ancha ? (
        <div className="dock-contenedor">
          <Dock theme="light" accentColor="#b7e63a" baseItemSize={50} magnification={74} distance={170} panelHeight={66} showLabels showIndicators
            items={PESTANAS.map((p) => ({
              icon: <Icono nombre={p.icono} tamano={22} />, label: p.etiqueta,
              active: p.ruta === ubicacion.pathname, onClick: () => navegar(p.ruta),
            }))} />
        </div>
      ) : (
        <nav className="barra-inferior" aria-label="Secciones">
          <div className="barra-inferior-interior">
            {PESTANAS.map((p) => (
              <NavLink key={p.ruta} to={p.ruta} end className={({ isActive }) => `pestana ${isActive ? 'activa' : ''}`}>
                {p.ruta === ubicacion.pathname && (
                  <motion.span layoutId="pestana-activa" className="pestana-fondo" transition={{ type: 'spring', bounce: 0.25, duration: 0.5 }} />
                )}
                <Icono nombre={p.icono} />
                <span>{p.etiqueta}</span>
              </NavLink>
            ))}
          </div>
        </nav>
      )}
    </div>
  )
}
