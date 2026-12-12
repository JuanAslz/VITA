import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { AnimatePresence, motion } from 'motion/react'
import { api } from '../../conexion/rutas'
import { guardarSesion } from '../../conexion/cliente'
import { aplicarErroresServidor } from '../../utilidades/formularios'
import { Campo } from '../../componentes/Campo'
import Aurora from '../../componentes/reactbits/Aurora/Aurora'
import SplitText from '../../componentes/reactbits/SplitText/SplitText'
import RotatingText from '../../componentes/reactbits/RotatingText/RotatingText'
import StarBorder from '../../componentes/reactbits/StarBorder/StarBorder'
import { esquemaLogin, esquemaRegistro, type DatosLogin, type DatosRegistro } from './esquemas'

type Modo = 'entrar' | 'registrar'

/** Pantalla de acceso: iniciar sesión o crear una cuenta nueva. */
export function PaginaAcceso({ alEntrar }: { alEntrar: () => void }) {
  const [modo, setModo] = useState<Modo>('entrar')

  return (
    <div className="acceso">
      <div className="acceso-fondo" aria-hidden>
        <Aurora colorStops={['#174a33', '#b7e63a', '#21613f']} amplitude={1.1} blend={0.55} speed={0.6} />
      </div>

      <div className="acceso-contenido">
        <div className="acceso-portada">
          <SplitText text="VITA" tag="h1" className="acceso-logo" splitType="chars" effect="rise" delay={90}
            duration={0.9} ease="power4.out" trigger="load" textAlign="left" />
          <p className="acceso-lema">
            <span>Tu plan para</span>{' '}
            <RotatingText texts={['comer mejor', 'entrenar fuerte', 'tomar agua', 'ver tu progreso']}
              mainClassName="acceso-rotativo" staggerDuration={0.02} rotationInterval={2400} effect="slide" />
          </p>
        </div>

        <motion.div className="acceso-tarjeta" initial={{ opacity: 0, y: 24, scale: 0.98 }} animate={{ opacity: 1, y: 0, scale: 1 }}
          transition={{ duration: 0.5, ease: [0.22, 1, 0.36, 1], delay: 0.15 }}>
          <div className="fichas acceso-pestanas" role="tablist" aria-label="Acceso">
            {(['entrar', 'registrar'] as const).map((m) => (
              <button key={m} type="button" role="tab" aria-selected={modo === m}
                className={`ficha ${modo === m ? 'seleccionado' : ''}`} onClick={() => setModo(m)}>
                {modo === m && <motion.span layoutId="pestana-acceso" className="ficha-fondo" transition={{ type: 'spring', bounce: 0.2, duration: 0.45 }} />}
                <span className="ficha-texto">{m === 'entrar' ? 'Iniciar sesión' : 'Crear cuenta'}</span>
              </button>
            ))}
          </div>

          <AnimatePresence mode="wait" initial={false}>
            <motion.div key={modo} initial={{ opacity: 0, x: modo === 'entrar' ? -16 : 16 }} animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: modo === 'entrar' ? 16 : -16 }} transition={{ duration: 0.22 }}>
              {modo === 'entrar' ? <FormularioLogin alEntrar={alEntrar} /> : <FormularioRegistro alEntrar={alEntrar} />}
            </motion.div>
          </AnimatePresence>
        </motion.div>
      </div>
    </div>
  )
}

function BotonEnviar({ ocupado, habilitado, texto }: { ocupado: boolean; habilitado: boolean; texto: string }) {
  return (
    <StarBorder as="button" type="submit" className="boton-estrella" disabled={!habilitado || ocupado}
      color="#b7e63a" duration={4} thickness={2} radius={12} backgroundColor="#174a33" textColor="#ffffff" hover="brighten" clickPulse>
      {ocupado ? 'Un momento…' : texto}
    </StarBorder>
  )
}

function FormularioLogin({ alEntrar }: { alEntrar: () => void }) {
  const [errorGeneral, setErrorGeneral] = useState('')
  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } = useForm<DatosLogin>({
    resolver: zodResolver(esquemaLogin), mode: 'onChange', defaultValues: { usuario: 'juan', contrasena: '' },
  })

  const enviar = handleSubmit(async (d) => {
    setErrorGeneral('')
    try {
      guardarSesion(await api.autenticacion.iniciarSesion(d.usuario.trim(), d.contrasena))
      alEntrar()
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, ['usuario', 'contrasena']))
    }
  })

  return (
    <form onSubmit={enviar} noValidate className="acceso-formulario">
      <Campo etiqueta="Usuario" error={errors.usuario}>
        {(p) => <input {...p} {...register('usuario')} autoComplete="username" autoFocus />}
      </Campo>
      <Campo etiqueta="Contraseña" error={errors.contrasena}>
        {(p) => <input {...p} {...register('contrasena')} type="password" autoComplete="current-password" />}
      </Campo>
      {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}
      <BotonEnviar ocupado={isSubmitting} habilitado={isValid} texto="Entrar" />
    </form>
  )
}

function FormularioRegistro({ alEntrar }: { alEntrar: () => void }) {
  const [errorGeneral, setErrorGeneral] = useState('')
  const { register, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } = useForm<DatosRegistro>({
    resolver: zodResolver(esquemaRegistro), mode: 'onChange',
    defaultValues: { nombre: '', cedula: '', usuario: '', contrasena: '', confirmar: '' },
  })

  const enviar = handleSubmit(async (d) => {
    setErrorGeneral('')
    try {
      guardarSesion(await api.autenticacion.registrar({
        usuario: d.usuario.trim(), contrasena: d.contrasena, nombre: d.nombre.trim(), cedula: d.cedula,
      }))
      alEntrar()
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, ['usuario', 'contrasena', 'nombre', 'cedula']))
    }
  })

  return (
    <form onSubmit={enviar} noValidate className="acceso-formulario">
      <Campo etiqueta="Tu nombre" error={errors.nombre}>
        {(p) => <input {...p} {...register('nombre')} autoComplete="name" autoFocus />}
      </Campo>
      <Campo etiqueta="Cédula" error={errors.cedula} ayuda="10 dígitos, cédula ecuatoriana">
        {(p) => <input {...p} {...register('cedula', { setValueAs: (v: string) => v.replace(/\D/g, '') })}
          inputMode="numeric" maxLength={10} autoComplete="off" />}
      </Campo>
      <Campo etiqueta="Usuario" error={errors.usuario} ayuda="Letras, números, punto o guion bajo">
        {(p) => <input {...p} {...register('usuario')} autoComplete="username" placeholder="maria.lopez" />}
      </Campo>
      <div className="cuadricula-2">
        <Campo etiqueta="Contraseña" error={errors.contrasena}>
          {(p) => <input {...p} {...register('contrasena')} type="password" autoComplete="new-password" />}
        </Campo>
        <Campo etiqueta="Repítela" error={errors.confirmar}>
          {(p) => <input {...p} {...register('confirmar')} type="password" autoComplete="new-password" />}
        </Campo>
      </div>
      {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}
      <BotonEnviar ocupado={isSubmitting} habilitado={isValid} texto="Crear cuenta y entrar" />
    </form>
  )
}
