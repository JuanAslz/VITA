import { useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { api } from '../../conexion/rutas'
import type { Alimento, Categoria } from '../../conexion/tipos'
import { aplicarErroresServidor } from '../../utilidades/formularios'
import { Hoja } from '../../componentes/Hoja'
import { Campo } from '../../componentes/Campo'
import { usarAviso } from '../../componentes/Aviso'
import { CAMPOS_ALIMENTO, esquemaAlimento, type EntradaAlimento, type SalidaAlimento } from './esquemaAlimento'

/** Formulario de crear / editar alimento. Guardar se habilita solo si todo es válido. */
export function HojaAlimento({ alimento, categorias, sugerirCodigo, alCerrar, alGuardar }: {
  alimento: Alimento | null; categorias: Categoria[]; sugerirCodigo: string
  alCerrar: () => void; alGuardar: (a: Alimento) => void
}) {
  const aviso = usarAviso()
  const esEdicion = alimento !== null
  const [errorGeneral, setErrorGeneral] = useState('')

  const { register, handleSubmit, setError, control, formState: { errors, isValid, isDirty, isSubmitting } } =
    useForm<EntradaAlimento, unknown, SalidaAlimento>({
      resolver: zodResolver(esquemaAlimento),
      mode: 'onChange',
      defaultValues: alimento
        ? {
            codigo: alimento.codigo, nombre: alimento.nombre, categoriaId: String(alimento.categoriaId),
            kcal: String(alimento.kcal), proteina: String(alimento.proteina), carbohidratos: String(alimento.carbohidratos),
            grasa: String(alimento.grasa), precioReferencial: Number(alimento.precioReferencial).toFixed(2),
          }
        : { codigo: sugerirCodigo, nombre: '', categoriaId: '', kcal: '', proteina: '', carbohidratos: '', grasa: '', precioReferencial: '' },
    })

  // Vista previa en vivo de los macros (por 100 g)
  const [p, c, g] = useWatch({ control, name: ['proteina', 'carbohidratos', 'grasa'] }).map((v) => Number(v) || 0)
  const suma = p + c + g

  const enviar = handleSubmit(async (datos) => {
    setErrorGeneral('')
    try {
      const guardado = esEdicion ? await api.alimentos.actualizar(alimento.id, datos) : await api.alimentos.crear(datos)
      aviso(esEdicion ? 'Alimento actualizado' : 'Alimento creado')
      alGuardar(guardado)
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, CAMPOS_ALIMENTO))
    }
  })

  return (
    <Hoja titulo={esEdicion ? `Editar ${alimento.codigo}` : 'Nuevo alimento'} alCerrar={alCerrar}>
      <form onSubmit={enviar} noValidate>
        <div className="cuadricula-2">
          <Campo etiqueta="Código" error={errors.codigo} ayuda="Formato ALI-000">
            {(pr) => <input {...pr} {...register('codigo')} autoComplete="off" className="mono" />}
          </Campo>
          <Campo etiqueta="Categoría" error={errors.categoriaId}>
            {(pr) => (
              <select {...pr} {...register('categoriaId')}>
                <option value="">Elige…</option>
                {categorias.map((cat) => <option key={cat.id} value={cat.id}>{cat.nombre}</option>)}
              </select>
            )}
          </Campo>
        </div>
        <Campo etiqueta="Nombre" error={errors.nombre}>
          {(pr) => <input {...pr} {...register('nombre')} autoComplete="off" placeholder="Ej. Quinua cocida" autoFocus={!esEdicion} />}
        </Campo>

        <fieldset className="grupo-campos">
          <legend>Valores por 100 g</legend>
          <div className="cuadricula-2">
            <Campo etiqueta="Energía (kcal)" error={errors.kcal}>
              {(pr) => <input {...pr} {...register('kcal')} inputMode="decimal" />}
            </Campo>
            <Campo etiqueta="Proteína (g)" error={errors.proteina}>
              {(pr) => <input {...pr} {...register('proteina', { deps: ['grasa'] })} inputMode="decimal" />}
            </Campo>
            <Campo etiqueta="Carbohidratos (g)" error={errors.carbohidratos}>
              {(pr) => <input {...pr} {...register('carbohidratos', { deps: ['grasa'] })} inputMode="decimal" />}
            </Campo>
            <Campo etiqueta="Grasa (g)" error={errors.grasa}>
              {(pr) => <input {...pr} {...register('grasa')} inputMode="decimal" />}
            </Campo>
          </div>
          <div className="barra-macros" aria-label={`Macros: ${suma.toFixed(1)} de 100 g`}>
            <i className="m-p" style={{ width: `${Math.min(p, 100)}%` }} />
            <i className="m-c" style={{ width: `${Math.min(c, 100)}%` }} />
            <i className="m-g" style={{ width: `${Math.min(g, 100)}%` }} />
          </div>
          <div className={`texto-pequeno tnum ${suma > 100 ? 'texto-peligro' : 'apagado'}`}>
            Macros: {suma.toFixed(1)} / 100 g
          </div>
        </fieldset>

        <Campo etiqueta="Precio referencial (USD por kg)" error={errors.precioReferencial}>
          {(pr) => <input {...pr} {...register('precioReferencial')} inputMode="decimal" placeholder="0.00" />}
        </Campo>

        {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}

        <div className="botones-fila">
          <button type="button" className="boton" onClick={alCerrar}>Cancelar</button>
          <button type="submit" className="boton principal" style={{ flex: 1 }} disabled={!isValid || isSubmitting || (esEdicion && !isDirty)}>
            {isSubmitting ? 'Guardando…' : esEdicion ? 'Guardar cambios' : 'Crear alimento'}
          </button>
        </div>
      </form>
    </Hoja>
  )
}
