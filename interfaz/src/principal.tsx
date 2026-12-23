import { StrictMode, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './estilos/global.css'
import { haySesion } from './conexion/cliente'
import { Disposicion } from './aplicacion/Disposicion'
import { ProveedorAviso } from './componentes/Aviso'
import { PaginaAcceso } from './funcionalidades/acceso/PaginaAcceso'
import { PaginaInicio } from './funcionalidades/inicio/PaginaInicio'
import { PaginaNutricion } from './funcionalidades/nutricion/PaginaNutricion'
import { PaginaAlimentos } from './funcionalidades/alimentos/PaginaAlimentos'
import { PaginaCitas } from './funcionalidades/citas/PaginaCitas'
import { PaginaEntrenamiento } from './funcionalidades/entrenamiento/PaginaEntrenamiento'
import { PaginaProgreso } from './funcionalidades/progreso/PaginaProgreso'

/** Raíz: si no hay sesión (JWT) muestra el acceso; si la hay, las rutas de la aplicación. */
function Raiz() {
  const [autenticado, setAutenticado] = useState(haySesion())
  if (!autenticado) return <PaginaAcceso alEntrar={() => setAutenticado(true)} />
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Disposicion />}>
          <Route path="/" element={<PaginaInicio />} />
          <Route path="/nutricion" element={<PaginaNutricion />} />
          <Route path="/alimentos" element={<PaginaAlimentos />} />
          <Route path="/entrenamiento" element={<PaginaEntrenamiento />} />
          <Route path="/progreso" element={<PaginaProgreso />} />
          <Route path="/citas" element={<PaginaCitas />} />
          <Route path="*" element={<PaginaInicio />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <ProveedorAviso>
      <Raiz />
    </ProveedorAviso>
  </StrictMode>,
)
