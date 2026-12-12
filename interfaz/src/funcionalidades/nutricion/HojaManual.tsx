import { useEffect, useState } from 'react'
import { useFieldArray, useForm, useWatch } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { AnimatePresence, motion } from 'motion/react'
import { api } from '../../conexion/rutas'
import type { Alimento, RanuraComida } from '../../conexion/tipos'
import { hoyZona, ahoraHM } from '../../utilidades/fechas'
import { aplicarErroresServidor, numero } from '../../utilidades/formularios'
import { Hoja } from '../../componentes/Hoja'
import { Campo } from '../../componentes/Campo'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'

// Cada ítem guarda los valores por 100 g del alimento elegido para calcular los totales.
const esquema = z.object({
  claveRanura: z.string().regex(/^c[1-5]$/, 'Elige la comida'),
  items: z.array(z.object({
    nombre: z.string().min(1),
    gramos: numero('Escribe los gramos').pipe(z.number().gt(0, 'Debe ser mayor que 0').max(5000, 'Máximo 5000 g')),
    kcal: z.number(), proteina: z.number(), carbohidratos: z.number(), grasa: z.number(),
  })).min(1, 'Añade al menos un alimento').max(30, 'Máximo 30 alimentos'),
})
type Entrada = z.input<typeof esquema>
type Salida = z.output<typeof esquema>

/** Registro manual: buscas alimentos del catálogo, pones gramos y se guarda cabecera + detalle en una transacción. */
export function HojaManual({ ranuras, claveInicial, alCerrar, alGuardar }: {
  ranuras: RanuraComida[]; claveInicial: string; alCerrar: () => void; alGuardar: () => void
}) {
  const aviso = usarAviso()
  const [busqueda, setBusqueda] = useState('')
  const [resultados, setResultados] = useState<Alimento[]>([])
  const [errorGeneral, setErrorGeneral] = useState('')

  const { register, control, handleSubmit, setError, formState: { errors, isValid, isSubmitting } } = useForm<Entrada, unknown, Salida>({
    resolver: zodResolver(esquema), mode: 'onChange', defaultValues: { claveRanura: claveInicial, items: [] },
  })
  const { fields, append, remove } = useFieldArray({ control, name: 'items' })
  const items = useWatch({ control, name: 'items' }) ?? []

  useEffect(() => {
    if (!busqueda.trim()) { setResultados([]); return }
    const t = setTimeout(() => {
      api.alimentos.listar({ busqueda, tamano: 6 }).then((r) => setResultados(r.contenido)).catch(() => {})
    }, 200)
    return () => clearTimeout(t)
  }, [busqueda])

  const totales = items.reduce(
    (a, it) => {
      const q = (Number(it.gramos) || 0) / 100
      return { kcal: a.kcal + it.kcal * q, proteina: a.proteina + it.proteina * q, carbohidratos: a.carbohidratos + it.carbohidratos * q, grasa: a.grasa + it.grasa * q }
    },
    { kcal: 0, proteina: 0, carbohidratos: 0, grasa: 0 },
  )
  const r1 = (v: number) => Math.round(v * 10) / 10

  const guardar = handleSubmit(async (d) => {
    setErrorGeneral('')
    try {
      await api.comidas.agregar({
        fecha: hoyZona(), claveRanura: d.claveRanura, nombre: ranuras.find((r) => r.claveRanura === d.claveRanura)?.nombre ?? 'Comida',
        estimado: false, hora: ahoraHM(), items: d.items.map((i) => ({ nombre: i.nombre, gramos: i.gramos })),
        kcal: Math.round(totales.kcal), proteina: r1(totales.proteina), carbohidratos: r1(totales.carbohidratos), grasa: r1(totales.grasa),
      })
      aviso('Comida registrada'); alGuardar()
    } catch (e) {
      setErrorGeneral(aplicarErroresServidor(e, setError, ['claveRanura']))
    }
  })

  return (
    <Hoja titulo="Registro manual" alCerrar={alCerrar}>
      <form onSubmit={guardar} noValidate>
        <Campo etiqueta="Comida" error={errors.claveRanura}>
          {(p) => (
            <select {...p} {...register('claveRanura')}>
              {ranuras.map((r) => <option key={r.claveRanura} value={r.claveRanura}>{r.nombre} · {r.hora}</option>)}
            </select>
          )}
        </Campo>

        <div className="campo">
          <label htmlFor="buscar-alimento">Buscar en el catálogo</label>
          <div className="buscador">
            <Icono nombre="buscar" tamano={18} />
            <input id="buscar-alimento" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} placeholder="Ej. pollo, arroz, aguacate…" autoComplete="off" />
          </div>
        </div>
        <AnimatePresence>
          {resultados.length > 0 && (
            <motion.div className="resultados" initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: 'auto' }} exit={{ opacity: 0, height: 0 }}>
              {resultados.map((a) => (
                <button key={a.id} type="button" className="resultado"
                  onClick={() => {
                    append({ nombre: a.nombre, gramos: '100', kcal: Number(a.kcal), proteina: Number(a.proteina), carbohidratos: Number(a.carbohidratos), grasa: Number(a.grasa) }, { shouldFocus: true })
                    setBusqueda(''); setResultados([])
                  }}>
                  <span>{a.nombre}</span><span className="apagado tnum">{Number(a.kcal)} kcal/100 g</span>
                </button>
              ))}
            </motion.div>
          )}
        </AnimatePresence>

        <div className="campo">
          <label>Añadidos</label>
          {fields.length === 0 && <span className={errors.items ? 'mensaje-error' : 'texto-pequeno apagado'}>{errors.items?.message ?? 'Nada aún.'}</span>}
          <AnimatePresence initial={false}>
            {fields.map((f, i) => (
              <motion.div key={f.id} className="item-comida" layout initial={{ opacity: 0, x: 20 }} animate={{ opacity: 1, x: 0 }} exit={{ opacity: 0, x: -20 }}>
                <div className="linea-registro">
                  <span style={{ flex: 1 }}>{f.nombre}</span>
                  <input {...register(`items.${i}.gramos`)} inputMode="decimal" aria-label={`Gramos de ${f.nombre}`}
                    aria-invalid={!!errors.items?.[i]?.gramos} />
                  <span className="apagado">g</span>
                  <button type="button" className="borrar" onClick={() => remove(i)} aria-label={`Quitar ${f.nombre}`}><Icono nombre="papelera" tamano={15} /></button>
                </div>
                {errors.items?.[i]?.gramos && <span className="mensaje-error">{errors.items[i]?.gramos?.message}</span>}
              </motion.div>
            ))}
          </AnimatePresence>
        </div>

        {fields.length > 0 && (
          <div className="totales tnum">
            <b>{Math.round(totales.kcal)} kcal</b>
            <span>P {Math.round(totales.proteina)} g</span><span>C {Math.round(totales.carbohidratos)} g</span><span>G {Math.round(totales.grasa)} g</span>
          </div>
        )}
        {errorGeneral && <div className="acceso-error" role="alert">{errorGeneral}</div>}
        <button className="boton principal bloque" type="submit" disabled={!isValid || isSubmitting}>
          {isSubmitting ? 'Guardando…' : 'Guardar comida'}
        </button>
      </form>
    </Hoja>
  )
}
