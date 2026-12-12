// Envoltorios de los componentes de React Bits (src/componentes/reactbits) con los valores de VITA.
// Todos respetan "reducir movimiento" del sistema operativo.
import { Children, type ReactNode } from 'react'
import { motion, useReducedMotion } from 'motion/react'
import SplitText from './reactbits/SplitText/SplitText'
import CountUp from './reactbits/CountUp/CountUp'
import SpotlightCard from './reactbits/SpotlightCard/SpotlightCard'
import BlurText from './reactbits/BlurText/BlurText'
import ShinyText from './reactbits/ShinyText/ShinyText'
import DecryptedText from './reactbits/DecryptedText/DecryptedText'
import Magnet from './reactbits/Magnet/Magnet'

/** Título de página: las letras suben una a una. */
export function Titulo({ texto }: { texto: string }) {
  return (
    <SplitText key={texto} text={texto} tag="h2" className="titulo-animado" splitType="chars" effect="rise"
      delay={28} duration={0.6} ease="power3.out" trigger="load" textAlign="left" />
  )
}

/** Saludo con desenfoque palabra por palabra. */
export function Saludo({ texto }: { texto: string }) {
  return <BlurText key={texto} text={texto} className="titulo-animado saludo" animateBy="words" direction="top" delay={110} trigger="load" />
}

/** Superetiqueta con brillo que recorre el texto. */
export function Brillo({ texto }: { texto: string }) {
  return <ShinyText text={texto} className="superetiqueta" color="#21613f" shineColor="#b7e63a" speed={3.2} />
}

/** Texto que se "descifra" al aparecer (para códigos como ALI-001). */
export function Descifrar({ texto, className }: { texto: string; className?: string }) {
  return <DecryptedText text={texto} className={className} animateOn="view" sequential revealDirection="start" speed={35} characters="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-" />
}

/** Número que cuenta desde 0 hasta el valor. */
export function Numero({ valor, decimales = 0 }: { valor: number; decimales?: number }) {
  return <CountUp to={valor} duration={1.1} decimals={decimales} separator="." trigger="load" className="tnum" />
}

/** Bloque que entra deslizándose al montar. Siempre termina visible (no depende del scroll). */
export function Aparecer({ children, retraso = 0, distancia = 24 }: { children: ReactNode; retraso?: number; distancia?: number }) {
  const reducir = useReducedMotion()
  return (
    <motion.div initial={reducir ? false : { opacity: 0, y: distancia }} animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.55, delay: retraso, ease: [0.22, 1, 0.36, 1] }}>
      {children}
    </motion.div>
  )
}

/** Lista cuyos hijos aparecen escalonados con desenfoque. */
export function Escalonado({ children, className }: { children: ReactNode; className?: string }) {
  const reducir = useReducedMotion()
  return (
    <motion.div className={className} initial={reducir ? false : 'oculto'} animate="visible"
      variants={{ oculto: {}, visible: { transition: { staggerChildren: 0.06 } } }}>
      {Children.map(children, (hijo) => (
        <motion.div variants={{ oculto: { opacity: 0, y: 12, filter: 'blur(6px)' }, visible: { opacity: 1, y: 0, filter: 'blur(0px)' } }}
          transition={{ duration: 0.45 }}>{hijo}</motion.div>
      ))}
    </motion.div>
  )
}

/** Tarjeta con foco de luz que sigue al puntero. */
export function TarjetaLuz({ children, className = '' }: { children: ReactNode; className?: string }) {
  return (
    <SpotlightCard className={`tarjeta tarjeta-luz ${className}`} spotlightColor="rgba(183, 230, 58, 0.22)" theme="light" spotlightSize={420}>
      {children}
    </SpotlightCard>
  )
}

/** Atrae suavemente el botón hacia el puntero. */
export function Iman({ children }: { children: ReactNode }) {
  return <Magnet padding={40} magnetStrength={6} maxOffset={10} wrapperClassName="iman">{children}</Magnet>
}
