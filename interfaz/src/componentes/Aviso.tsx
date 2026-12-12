import { createContext, useCallback, useContext, useRef, useState, type ReactNode } from 'react'

// Contexto del aviso emergente: cualquier componente lo llama con usarAviso()
const ContextoAviso = createContext<(mensaje: string) => void>(() => {})
export const usarAviso = () => useContext(ContextoAviso)

export function ProveedorAviso({ children }: { children: ReactNode }) {
  const [mensaje, setMensaje] = useState('')
  const [visible, setVisible] = useState(false)
  const temporizador = useRef<number | undefined>(undefined)

  const mostrar = useCallback((texto: string) => {
    setMensaje(texto); setVisible(true)
    window.clearTimeout(temporizador.current)
    temporizador.current = window.setTimeout(() => setVisible(false), 1900)
  }, [])

  return (
    <ContextoAviso.Provider value={mostrar}>
      {children}
      <div className={`aviso-emergente ${visible ? 'mostrar' : ''}`} role="status" aria-live="polite">{mensaje}</div>
    </ContextoAviso.Provider>
  )
}
