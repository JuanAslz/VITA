import type { RegistroPeso } from '../../conexion/tipos'
import { formatoCorto } from '../../utilidades/fechas'

/** Gráfico SVG de la tendencia de peso, a escala, con línea de meta. */
export function GraficoPeso({ pesos, meta }: { pesos: RegistroPeso[]; meta: number | null }) {
  const W = 560, H = 220, margenIzq = 42, margenDer = 14, margenSup = 16, margenInf = 28
  const aTiempo = (f: string) => { const [a, m, d] = f.split('-').map(Number); return new Date(a, m - 1, d).getTime() }
  const xs = pesos.map((e) => aTiempo(e.fecha))
  const minX = Math.min(...xs), maxX = Math.max(...xs), rangoX = maxX - minX || 1
  let valores = pesos.map((e) => e.kg); if (meta) valores = valores.concat([meta])
  let minV = Math.min(...valores), maxV = Math.max(...valores)
  const margen = Math.max((maxV - minV) * 0.15, 0.6); minV -= margen; maxV += margen
  const rangoV = maxV - minV || 1
  const X = (t: number) => margenIzq + ((t - minX) / rangoX) * (W - margenIzq - margenDer)
  const Y = (v: number) => margenSup + (1 - (v - minV) / rangoV) * (H - margenSup - margenInf)
  const puntos = pesos.map((e) => [X(aTiempo(e.fecha)), Y(e.kg)] as const)
  const linea = puntos.map((p, i) => `${i ? 'L' : 'M'}${p[0].toFixed(1)} ${p[1].toFixed(1)}`).join(' ')
  const area = `${linea} L ${puntos[puntos.length - 1][0].toFixed(1)} ${H - margenInf} L ${puntos[0][0].toFixed(1)} ${H - margenInf} Z`
  const redondear = (v: number) => Math.round(v * 10) / 10

  const cuadricula = []
  for (let i = 0; i <= 3; i++) {
    const v = minV + (rangoV * i) / 3, y = Y(v)
    cuadricula.push(<g key={i}><line x1={margenIzq} y1={y} x2={W - margenDer} y2={y} stroke="var(--borde)" /><text x={margenIzq - 7} y={y + 4} fontSize={11} textAnchor="end">{redondear(v)}</text></g>)
  }
  const indices = [0, Math.floor((pesos.length - 1) / 2), pesos.length - 1].filter((v, i, a) => a.indexOf(v) === i)

  let lineaMeta = null
  if (meta && meta >= minV && meta <= maxV) {
    const y = Y(meta)
    lineaMeta = <g><line x1={margenIzq} y1={y} x2={W - margenDer} y2={y} stroke="var(--lima-2)" strokeWidth={1.5} strokeDasharray="5 4" /><text x={W - margenDer} y={y - 6} fontSize={10.5} textAnchor="end" fill="var(--verde-3)">meta {redondear(meta)}</text></g>
  }
  const ultimo = puntos[puntos.length - 1]

  return (
    <div className="envoltura-grafico">
      <svg className="grafico" viewBox={`0 0 ${W} ${H}`} role="img" aria-label="Tendencia de peso">
        <defs><linearGradient id="degradado" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stopColor="var(--verde-3)" stopOpacity="0.2" /><stop offset="1" stopColor="var(--verde-3)" stopOpacity="0" /></linearGradient></defs>
        {cuadricula}{lineaMeta}
        <path d={area} fill="url(#degradado)" />
        <path d={linea} fill="none" stroke="var(--verde)" strokeWidth={2.5} strokeLinecap="round" strokeLinejoin="round" />
        {puntos.map((p, i) => <circle key={i} cx={p[0]} cy={p[1]} r={2.6} fill="var(--marfil-2)" stroke="var(--verde)" strokeWidth={2} />)}
        <circle cx={ultimo[0]} cy={ultimo[1]} r={4.5} fill="var(--verde)" />
        {indices.map((i) => {
          const x = X(aTiempo(pesos[i].fecha)); const alineacion = i === 0 ? 'start' : i === pesos.length - 1 ? 'end' : 'middle'
          return <text key={i} x={x} y={H - 8} fontSize={11} textAnchor={alineacion}>{formatoCorto(pesos[i].fecha)}</text>
        })}
      </svg>
    </div>
  )
}
