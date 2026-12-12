// Cliente SOAP hecho a mano: arma el sobre XML, lo envía con Content-Type text/xml
// y lee la respuesta (o el SOAP Fault) con DOMParser. No usa librerías generadas.

const URL_SOAP = '/soap/alimentos'
const NS = 'http://vita.com/soap/alimentos'

export interface AlimentoSoap {
  codigo: string
  nombre: string
  categoria: string
  kcal: string
  proteina: string
  carbohidratos: string
  grasa: string
  precioReferencial: string
  origen?: string
}

export interface ErrorCampo { campo: string; mensaje: string }

export interface Intercambio {
  operacion: string
  peticion: string
  respuesta: string
  estado: number
  ms: number
  alimento?: AlimentoSoap
  fault?: { mensaje: string; codigo: string; errores: ErrorCampo[] }
}

const escapar = (v: string) =>
  v.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')

function sobre(cuerpo: string): string {
  return `<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ali="${NS}">
  <soapenv:Header/>
  <soapenv:Body>
${cuerpo}
  </soapenv:Body>
</soapenv:Envelope>`
}

async function enviar(operacion: string, xml: string): Promise<Intercambio> {
  const inicio = performance.now()
  const res = await fetch(URL_SOAP, {
    method: 'POST',
    headers: { 'Content-Type': 'text/xml; charset=utf-8', SOAPAction: '""' },
    body: xml,
  })
  const texto = await res.text()
  const ms = Math.round(performance.now() - inicio)
  const resultado: Intercambio = { operacion, peticion: xml, respuesta: formatear(texto), estado: res.status, ms }

  const doc = new DOMParser().parseFromString(texto, 'text/xml')
  const fault = doc.getElementsByTagNameNS('*', 'Fault')[0]
  if (fault) {
    const texto = (tag: string, raiz: Element = fault) => raiz.getElementsByTagName(tag)[0]?.textContent ?? ''
    const errores = Array.from(fault.getElementsByTagName('error')).map((e) => ({
      campo: texto('campo', e),
      mensaje: texto('mensaje', e),
    }))
    resultado.fault = { mensaje: texto('faultstring'), codigo: texto('codigo'), errores }
    return resultado
  }
  const nodo = doc.getElementsByTagName('alimento')[0]
  if (nodo) {
    const leer = (tag: string) => nodo.getElementsByTagName(tag)[0]?.textContent ?? ''
    resultado.alimento = {
      codigo: leer('codigo'), nombre: leer('nombre'), categoria: leer('categoria'), kcal: leer('kcal'),
      proteina: leer('proteina'), carbohidratos: leer('carbohidratos'), grasa: leer('grasa'),
      precioReferencial: leer('precioReferencial'), origen: leer('origen'),
    }
  }
  return resultado
}

export function consultarAlimento(codigo: string): Promise<Intercambio> {
  return enviar('consultarAlimento', sobre(`    <ali:consultarAlimento>
      <codigo>${escapar(codigo.trim())}</codigo>
    </ali:consultarAlimento>`))
}

export function registrarAlimento(a: AlimentoSoap): Promise<Intercambio> {
  const campo = (tag: keyof AlimentoSoap) => `        <${tag}>${escapar(String(a[tag] ?? '').trim())}</${tag}>`
  return enviar('registrarAlimento', sobre(`    <ali:registrarAlimento>
      <alimento>
${(['codigo', 'nombre', 'categoria', 'kcal', 'proteina', 'carbohidratos', 'grasa', 'precioReferencial'] as const).map(campo).join('\n')}
      </alimento>
    </ali:registrarAlimento>`))
}

/** Sangría simple para que el XML de la respuesta se lea en pantalla. */
function formatear(xml: string): string {
  const partes = xml.replace(/>\s+</g, '><').split(/(<[^>]+>)/).filter((p) => p.trim() !== '')
  const lineas: string[] = []
  let nivel = 0
  for (let i = 0; i < partes.length; i++) {
    const p = partes[i]
    const sangria = () => '  '.repeat(nivel)
    if (p.startsWith('</')) {
      nivel = Math.max(nivel - 1, 0)
      lineas.push(sangria() + p)
    } else if (p.startsWith('<?') || p.startsWith('<!') || p.endsWith('/>')) {
      lineas.push(sangria() + p)
    } else if (p.startsWith('<')) {
      // <tag>texto</tag> en una sola línea
      if (partes[i + 1] && !partes[i + 1].startsWith('<') && partes[i + 2]?.startsWith('</')) {
        lineas.push(sangria() + p + partes[i + 1] + partes[i + 2])
        i += 2
      } else {
        lineas.push(sangria() + p)
        nivel++
      }
    } else {
      lineas.push(sangria() + p)
    }
  }
  return lineas.join('\n')
}
