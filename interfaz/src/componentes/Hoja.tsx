import { useEffect, type ReactNode } from 'react'
import { Icono } from './Icono'

/** Hoja modal inferior reutilizable (se cierra con Escape o al tocar el fondo). */
export function Hoja({ titulo, alCerrar, children }: { titulo: string; alCerrar: () => void; children: ReactNode }) {
  useEffect(() => {
    const alPulsar = (e: KeyboardEvent) => { if (e.key === 'Escape') alCerrar() }
    document.addEventListener('keydown', alPulsar)
    return () => document.removeEventListener('keydown', alPulsar)
  }, [alCerrar])

  return (
    <div className="fondo" onClick={(e) => { if (e.target === e.currentTarget) alCerrar() }}>
      <div className="hoja" role="dialog" aria-modal="true" aria-label={titulo}>
        <div className="hoja-cabecera">
          <h3>{titulo}</h3>
          <button className="cerrar" onClick={alCerrar} aria-label="Cerrar"><Icono nombre="cerrar" tamano={18} /></button>
        </div>
        {children}
      </div>
    </div>
  )
}
