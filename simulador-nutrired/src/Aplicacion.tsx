import { useState, type FormEvent } from 'react'
import { consultarAlimento, registrarAlimento, type AlimentoSoap, type Intercambio } from './soap.ts'

const CATEGORIAS = [
  ['PRO', 'Proteína'], ['CAR', 'Carbohidrato'], ['LEG', 'Legumbre'], ['FRU', 'Fruta'],
  ['VER', 'Verdura'], ['GRA', 'Grasa'], ['LAC', 'Lácteo'], ['EXT', 'Extra'],
] as const

const VACIO: AlimentoSoap = {
  codigo: '', nombre: '', categoria: 'LEG', kcal: '', proteina: '', carbohidratos: '', grasa: '', precioReferencial: '',
}

const EJEMPLO: AlimentoSoap = {
  codigo: 'ALI-' + String(Math.floor(500 + Math.random() * 400)), nombre: 'Chocho desamargado', categoria: 'LEG',
  kcal: '151', proteina: '11.6', carbohidratos: '9.6', grasa: '9.6', precioReferencial: '3.20',
}

export function Aplicacion() {
  const [codigo, setCodigo] = useState('ALI-001')
  const [form, setForm] = useState<AlimentoSoap>(VACIO)
  const [historial, setHistorial] = useState<Intercambio[]>([])
  const [ocupado, setOcupado] = useState<'consultar' | 'registrar' | null>(null)
  const [errorRed, setErrorRed] = useState('')
  const ultimo = historial[0]

  async function ejecutar(tipo: 'consultar' | 'registrar', accion: () => Promise<Intercambio>) {
    setOcupado(tipo)
    setErrorRed('')
    try {
      const r = await accion()
      setHistorial((h) => [r, ...h].slice(0, 12))
    } catch {
      setErrorRed('No hay conexión con VITA. ¿Está corriendo el servidor (puerto 8081)?')
    } finally {
      setOcupado(null)
    }
  }

  const onConsultar = (e: FormEvent) => {
    e.preventDefault()
    ejecutar('consultar', () => consultarAlimento(codigo))
  }
  const onRegistrar = (e: FormEvent) => {
    e.preventDefault()
    ejecutar('registrar', () => registrarAlimento(form))
  }
  const cambiar = (k: keyof AlimentoSoap) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [k]: e.target.value }))

  const erroresUltimo = ultimo?.operacion === 'registrarAlimento' ? ultimo.fault?.errores ?? [] : []
  const errorDe = (campo: string) => erroresUltimo.find((e) => e.campo === campo)?.mensaje

  return (
    <div className="pagina">
      <header className="barra">
        <div className="marca">
          <span className="logo" aria-hidden>
            <svg viewBox="0 0 32 32" width="28" height="28"><circle cx="8" cy="8" r="4" /><circle cx="24" cy="8" r="4" /><circle cx="16" cy="24" r="4" /><path d="M8 8 L24 8 L16 24 Z" fill="none" strokeWidth="2" /></svg>
          </span>
          <div>
            <strong>NutriRed</strong>
            <small>Portal de proveedores · Integración SOAP</small>
          </div>
        </div>
        <div className="destino">
          <span className="punto" /> Conectado a <code>VITA · /soap/alimentos</code>
          <a href="/soap/alimentos?wsdl" target="_blank" rel="noreferrer">Ver WSDL</a>
        </div>
      </header>

      <main className="rejilla">
        <section className="tarjeta">
          <h2><span className="num">01</span> Consultar alimento</h2>
          <p className="ayuda">Pide a VITA un alimento real por su código. Operación <code>consultarAlimento</code>.</p>
          <form onSubmit={onConsultar} className="fila">
            <label className="campo crece">
              <span>Código</span>
              <input value={codigo} onChange={(e) => setCodigo(e.target.value.toUpperCase())} placeholder="ALI-001" />
            </label>
            <button className="boton" disabled={ocupado !== null || !codigo.trim()}>
              {ocupado === 'consultar' ? 'Consultando…' : 'Consultar'}
            </button>
          </form>

          {ultimo?.operacion === 'consultarAlimento' && (
            ultimo.alimento ? (
              <dl className="ficha">
                <div><dt>Código</dt><dd>{ultimo.alimento.codigo}</dd></div>
                <div className="ancho"><dt>Nombre</dt><dd>{ultimo.alimento.nombre}</dd></div>
                <div><dt>Categoría</dt><dd>{ultimo.alimento.categoria}</dd></div>
                <div><dt>kcal</dt><dd>{ultimo.alimento.kcal}</dd></div>
                <div><dt>Prot.</dt><dd>{ultimo.alimento.proteina} g</dd></div>
                <div><dt>Carb.</dt><dd>{ultimo.alimento.carbohidratos} g</dd></div>
                <div><dt>Grasa</dt><dd>{ultimo.alimento.grasa} g</dd></div>
                <div><dt>Precio</dt><dd>${ultimo.alimento.precioReferencial}/kg</dd></div>
                <div><dt>Origen</dt><dd><span className={'sello ' + ultimo.alimento.origen?.toLowerCase()}>{ultimo.alimento.origen}</span></dd></div>
              </dl>
            ) : ultimo.fault && <Fault f={ultimo.fault} />
          )}
        </section>

        <section className="tarjeta">
          <h2><span className="num">02</span> Registrar alimento en VITA</h2>
          <p className="ayuda">
            Envía un alimento de nuestro catálogo. Operación <code>registrarAlimento</code>; en VITA aparece con origen <b>NUTRIRED</b>.
          </p>
          <form onSubmit={onRegistrar} className="formulario" noValidate>
            <Campo etiqueta="Código" valor={form.codigo} onChange={cambiar('codigo')} error={errorDe('codigo')} placeholder="ALI-500" />
            <Campo etiqueta="Nombre" valor={form.nombre} onChange={cambiar('nombre')} error={errorDe('nombre')} ancho />
            <label className="campo">
              <span>Categoría</span>
              <select value={form.categoria} onChange={cambiar('categoria')}>
                {CATEGORIAS.map(([c, n]) => <option key={c} value={c}>{c} · {n}</option>)}
              </select>
              {errorDe('categoria') && <em>{errorDe('categoria')}</em>}
            </label>
            <Campo etiqueta="kcal /100 g" valor={form.kcal} onChange={cambiar('kcal')} error={errorDe('kcal')} numero />
            <Campo etiqueta="Proteína g" valor={form.proteina} onChange={cambiar('proteina')} error={errorDe('proteina')} numero />
            <Campo etiqueta="Carbohidratos g" valor={form.carbohidratos} onChange={cambiar('carbohidratos')} error={errorDe('carbohidratos')} numero />
            <Campo etiqueta="Grasa g" valor={form.grasa} onChange={cambiar('grasa')} error={errorDe('grasa')} numero />
            <Campo etiqueta="Precio USD/kg" valor={form.precioReferencial} onChange={cambiar('precioReferencial')} error={errorDe('precioReferencial')} numero />
            {errorDe('macrosCoherentes') && <p className="aviso ancho">{errorDe('macrosCoherentes')}</p>}
            <div className="acciones ancho">
              <button type="button" className="boton secundario" onClick={() => setForm(EJEMPLO)}>Cargar ejemplo</button>
              <button type="button" className="boton secundario" onClick={() => setForm({ ...EJEMPLO, codigo: 'MAL', kcal: '-1', proteina: '80', carbohidratos: '40' })}>
                Probar datos inválidos
              </button>
              <button className="boton" disabled={ocupado !== null}>
                {ocupado === 'registrar' ? 'Enviando…' : 'Enviar a VITA'}
              </button>
            </div>
          </form>
          {ultimo?.operacion === 'registrarAlimento' && (
            ultimo.alimento
              ? <p className="exito">Registrado en VITA: <b>{ultimo.alimento.codigo}</b> · {ultimo.alimento.nombre} (origen {ultimo.alimento.origen})</p>
              : ultimo.fault && <Fault f={ultimo.fault} />
          )}
        </section>

        <section className="tarjeta trafico">
          <h2><span className="num">03</span> Tráfico SOAP</h2>
          {errorRed && <p className="aviso">{errorRed}</p>}
          {!ultimo && !errorRed && <p className="ayuda">Aquí verás el sobre XML que enviamos y la respuesta exacta de VITA.</p>}
          {ultimo && (
            <>
              <div className="meta">
                <code>{ultimo.operacion}</code>
                <span className={'http ' + (ultimo.estado < 300 ? 'ok' : 'mal')}>HTTP {ultimo.estado}</span>
                <span>{ultimo.ms} ms</span>
                <span>Content-Type: text/xml</span>
              </div>
              <div className="xmls">
                <div><h3>Petición</h3><pre>{ultimo.peticion}</pre></div>
                <div><h3>Respuesta</h3><pre>{ultimo.respuesta}</pre></div>
              </div>
            </>
          )}
          {historial.length > 1 && (
            <ol className="historial">
              {historial.slice(1).map((h, i) => (
                <li key={i}>
                  <code>{h.operacion}</code>
                  <span className={'http ' + (h.estado < 300 ? 'ok' : 'mal')}>{h.estado}</span>
                  <span>{h.alimento?.codigo ?? h.fault?.codigo}</span>
                </li>
              ))}
            </ol>
          )}
        </section>
      </main>
      <footer className="pie">NutriRed es un sistema externo simulado para la integración con VITA · Puerto 5190</footer>
    </div>
  )
}

function Campo(p: {
  etiqueta: string; valor: string; onChange: (e: { target: { value: string } }) => void
  error?: string; placeholder?: string; numero?: boolean; ancho?: boolean
}) {
  return (
    <label className={'campo' + (p.ancho ? ' ancho' : '') + (p.error ? ' con-error' : '')}>
      <span>{p.etiqueta}</span>
      <input value={p.valor} onChange={p.onChange} placeholder={p.placeholder} inputMode={p.numero ? 'decimal' : undefined} />
      {p.error && <em>{p.error}</em>}
    </label>
  )
}

function Fault({ f }: { f: NonNullable<Intercambio['fault']> }) {
  return (
    <div className="fault">
      <strong>SOAP Fault · {f.codigo}</strong>
      <p>{f.mensaje}</p>
      {f.errores.length > 0 && (
        <ul>{f.errores.map((e, i) => <li key={i}><code>{e.campo}</code> {e.mensaje}</li>)}</ul>
      )}
    </div>
  )
}
