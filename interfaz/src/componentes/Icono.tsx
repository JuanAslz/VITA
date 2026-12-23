// Conjunto de iconos SVG de línea (sin dependencias).
const TRAZOS: Record<string, string> = {
  inicio: 'M3 10.5 12 4l9 6.5M5 9.5V20h5v-5h4v5h5V9.5',
  nutricion: 'M7 3v8a3 3 0 0 0 6 0V3M10 3v18M17 3c-1.5 1-2 3-2 6s.5 5 2 6v6',
  entrenamiento: 'M6.5 6.5 17.5 17.5M4 9l2-2m12 12 2-2M7 4l2 2M15 16l2 2M4 15l2 2M18 5l2 2',
  progreso: 'M4 19V5m0 14h16M8 15l3-4 3 3 4-6',
  agua: 'M12 3s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11Z',
  camara: 'M4 7h3l1.5-2h7L17 7h3a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1Zm8 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z',
  mas: 'M12 5v14M5 12h14',
  check: 'M5 13l4 4 10-11',
  papelera: 'M4 7h16M9 7V5h6v2m-8 0 1 13h8l1-13',
  cerrar: 'M6 6l12 12M18 6 6 18',
  info: 'M12 8h.01M11 12h1v5h1M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18Z',
  mover: 'M5 9l-3 3 3 3M9 5l3-3 3 3M15 19l-3 3-3-3M19 9l3 3-3 3M2 12h20M12 2v20',
  editar: 'M4 20h4L18 10l-4-4L4 16v4ZM14 6l4 4',
  flecha: 'M6 9l6 6 6-6',
  buscar: 'M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14Zm9 16-4.2-4.2',
  enlace: 'M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1',
  cita: 'M5 6h14v14H5zM5 10h14M9 4v4M15 4v4M9.5 15l2 2 3.5-3.5',
  catalogo: 'M4 5h6v6H4zM14 5h6v6h-6zM4 15h6v4H4zM14 15h6v4h-6z',
}

export function Icono({ nombre, tamano = 22 }: { nombre: string; tamano?: number }) {
  return (
    <svg viewBox="0 0 24 24" width={tamano} height={tamano} fill="none" stroke="currentColor"
      strokeWidth={1.9} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d={TRAZOS[nombre] ?? ''} />
    </svg>
  )
}
