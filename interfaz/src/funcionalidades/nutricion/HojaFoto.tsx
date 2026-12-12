import { useRef, useState } from 'react'
import { api } from '../../conexion/rutas'
import type { EstimacionAlimento, RanuraComida } from '../../conexion/tipos'
import { hoyZona, ahoraHM } from '../../utilidades/fechas'
import { Hoja } from '../../componentes/Hoja'
import { Icono } from '../../componentes/Icono'
import { usarAviso } from '../../componentes/Aviso'
import { ranuraSugerida } from './PaginaNutricion'

type Fase = 'inicio' | 'analizando' | 'revision' | 'error'

/** Escaneo por foto: la IA sugiere alimentos y porciones; tú corriges y guardas. */
export function HojaFoto({ ranuras, alCerrar, alGuardar }: {
  ranuras: RanuraComida[]; alCerrar: () => void; alGuardar: () => void
}) {
  const aviso = usarAviso()
  const selectorArchivo = useRef<HTMLInputElement>(null)
  const [fase, setFase] = useState<Fase>('inicio')
  const [vistaPrevia, setVistaPrevia] = useState<string | null>(null)
  const [estimaciones, setEstimaciones] = useState<EstimacionAlimento[]>([])
  const [claveRanura, setClaveRanura] = useState(ranuraSugerida())
  const [error, setError] = useState('')

  const alSeleccionarArchivo = async (archivo: File) => {
    const url = URL.createObjectURL(archivo)
    setVistaPrevia(url); setFase('analizando'); setError('')
    try {
      const { imagen, tipoMime } = await prepararImagen(archivo)
      const respuesta = await api.foto.analizar(imagen, tipoMime)
      URL.revokeObjectURL(url); setVistaPrevia(null) // la foto se descarta tras el análisis
      setEstimaciones(respuesta.items.map((i) => ({ ...i, g: i.g || 100 })))
      setFase('revision')
    } catch (e) {
      setError((e as Error).message || 'No se pudo analizar la foto')
      setFase('error')
    }
  }

  const totalKcal = estimaciones.reduce((s, g) => s + (g.kcal * g.g) / 100, 0)

  const guardar = async () => {
    const t = estimaciones.reduce(
      (a, g) => {
        const q = g.g / 100
        return {
          kcal: a.kcal + g.kcal * q, proteina: a.proteina + g.proteina * q,
          carbohidratos: a.carbohidratos + g.carbohidratos * q, grasa: a.grasa + g.grasa * q,
        }
      },
      { kcal: 0, proteina: 0, carbohidratos: 0, grasa: 0 },
    )
    await api.comidas.agregar({
      fecha: hoyZona(), claveRanura, nombre: ranuras.find((r) => r.claveRanura === claveRanura)?.nombre,
      estimado: true, hora: ahoraHM(),
      items: estimaciones.map((g) => ({ nombre: g.nombre, gramos: g.g })),
      kcal: Math.round(t.kcal), proteina: t.proteina, carbohidratos: t.carbohidratos, grasa: t.grasa,
    })
    aviso('Comida guardada (estimación)'); alGuardar()
  }

  return (
    <Hoja titulo="Escanear comida" alCerrar={alCerrar}>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        {fase === 'inicio' && (
          <>
            <button className="boton principal bloque" onClick={() => selectorArchivo.current?.click()}>
              <Icono nombre="camara" tamano={16} /> Tomar o elegir foto
            </button>
            <div className="anuncio info">
              <Icono nombre="info" tamano={18} />
              <div>La foto se analiza para <b>sugerir</b> alimentos y porciones; tú corriges y añades lo poco visible (aceite, salsas). El resultado es una <b>estimación</b>. La foto <b>no se guarda</b>. Necesita conexión.</div>
            </div>
          </>
        )}

        {vistaPrevia && <img className="vista-foto" src={vistaPrevia} alt="plato" />}

        {fase === 'analizando' && (
          <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}><span className="girar" /><span className="apagado pequeno">Analizando la foto…</span></div>
        )}

        {fase === 'error' && (
          <div className="anuncio info"><Icono nombre="info" tamano={18} /><div>{error}. Puedes usar el registro manual.</div></div>
        )}

        {fase === 'revision' && (
          <>
            <div className="anuncio"><Icono nombre="check" tamano={18} /><div><b>Estimación</b> de lo que se ve. Corrige las cantidades y añade lo poco visible.</div></div>
            {estimaciones.map((g, indice) => (
              <div className="ejercicio" key={indice} style={{ padding: '10px 12px' }}>
                <div className="linea-registro">
                  <input value={g.nombre} placeholder="alimento" style={{ flex: 1, width: 'auto', textAlign: 'left' }}
                    onChange={(e) => setEstimaciones(estimaciones.map((x, i) => i === indice ? { ...x, nombre: e.target.value } : x))} />
                  <input type="number" inputMode="numeric" value={g.g}
                    onChange={(e) => setEstimaciones(estimaciones.map((x, i) => i === indice ? { ...x, g: Number(e.target.value) || 0 } : x))} />
                  <span className="apagado">g</span>
                  <button type="button" className="borrar" onClick={() => setEstimaciones(estimaciones.filter((_, i) => i !== indice))}><Icono nombre="papelera" tamano={15} /></button>
                </div>
                <div className="texto-pequeno apagado tnum" style={{ marginTop: 4 }}>{Math.round((g.kcal * g.g) / 100)} kcal · por 100g: {Math.round(g.kcal)} kcal</div>
              </div>
            ))}
            <button type="button" className="boton pequeno" onClick={() => setEstimaciones([...estimaciones, { nombre: '', g: 10, kcal: 0, proteina: 0, carbohidratos: 0, grasa: 0 }])}>+ Añadir ingrediente</button>
            <div className="tnum" style={{ fontWeight: 600 }}>Total estimado: {Math.round(totalKcal)} kcal</div>
            <div className="campo"><label>Comida</label>
              <select value={claveRanura} onChange={(e) => setClaveRanura(e.target.value)}>
                {ranuras.map((r) => <option key={r.claveRanura} value={r.claveRanura}>{r.nombre}</option>)}
              </select>
            </div>
            <button className="boton principal bloque" onClick={guardar}>Confirmar y guardar</button>
          </>
        )}

        <input ref={selectorArchivo} type="file" accept="image/*" capture="environment" style={{ display: 'none' }}
          onChange={(e) => { const archivo = e.target.files?.[0]; if (archivo) alSeleccionarArchivo(archivo) }} />
      </div>
    </Hoja>
  )
}

const LADO_MAXIMO = 1024

/**
 * Reduce la foto a 1024 px por lado y la recomprime en JPEG antes de enviarla:
 * una foto de celular pasa de 3–5 MB a ~150 KB, así sube y se analiza mucho más rápido.
 */
async function prepararImagen(archivo: File): Promise<{ imagen: string; tipoMime: string }> {
  try {
    const mapa = await createImageBitmap(archivo)
    const escala = Math.min(1, LADO_MAXIMO / Math.max(mapa.width, mapa.height))
    const lienzo = document.createElement('canvas')
    lienzo.width = Math.round(mapa.width * escala)
    lienzo.height = Math.round(mapa.height * escala)
    lienzo.getContext('2d')!.drawImage(mapa, 0, 0, lienzo.width, lienzo.height)
    mapa.close()
    return { imagen: lienzo.toDataURL('image/jpeg', 0.8).split(',')[1], tipoMime: 'image/jpeg' }
  } catch {
    // Si el navegador no puede decodificarla (formato raro), se envía tal cual.
    return { imagen: await aBase64(archivo), tipoMime: archivo.type || 'image/jpeg' }
  }
}

function aBase64(archivo: File): Promise<string> {
  return new Promise((resolver, rechazar) => {
    const lector = new FileReader()
    lector.onload = () => resolver(String(lector.result).split(',')[1])
    lector.onerror = rechazar
    lector.readAsDataURL(archivo)
  })
}
