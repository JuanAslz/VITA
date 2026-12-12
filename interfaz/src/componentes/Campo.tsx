import { type ReactNode, useId } from 'react'
import type { FieldError } from 'react-hook-form'
import { AnimatePresence, motion } from 'motion/react'

/**
 * Campo de formulario con su etiqueta y su mensaje de error debajo.
 * El input lo pasa el padre (ya registrado con React Hook Form); aquí solo se conecta la accesibilidad.
 */
export function Campo({ etiqueta, error, ayuda, children, className = '' }: {
  etiqueta: string; error?: FieldError | { message?: string }; ayuda?: string; children: (props: CampoProps) => ReactNode; className?: string
}) {
  const id = useId()
  const idMensaje = `${id}-mensaje`
  return (
    <div className={`campo ${error ? 'con-error' : ''} ${className}`}>
      <label htmlFor={id}>{etiqueta}</label>
      {children({ id, 'aria-invalid': !!error, 'aria-describedby': error || ayuda ? idMensaje : undefined })}
      <AnimatePresence initial={false} mode="wait">
        {error?.message ? (
          <motion.span key="error" id={idMensaje} className="mensaje-error" role="alert"
            initial={{ opacity: 0, y: -4 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -4 }} transition={{ duration: 0.18 }}>
            {error.message}
          </motion.span>
        ) : ayuda ? (
          <span key="ayuda" id={idMensaje} className="texto-pequeno apagado">{ayuda}</span>
        ) : null}
      </AnimatePresence>
    </div>
  )
}

export interface CampoProps { id: string; 'aria-invalid': boolean; 'aria-describedby'?: string }
