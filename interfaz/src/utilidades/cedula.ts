// Validación de cédula ecuatoriana (10 dígitos, módulo 10). Igual que CedulaEcuador.java en el backend.
export function esCedulaValida(cedula: string): boolean {
  if (!/^\d{10}$/.test(cedula)) return false

  const provincia = Number(cedula.slice(0, 2))
  if (!((provincia >= 1 && provincia <= 24) || provincia === 30)) return false

  let suma = 0
  for (let i = 0; i < 9; i++) {
    let d = Number(cedula[i])
    if (i % 2 === 0) { // posiciones impares (1.ª, 3.ª…) se multiplican por 2
      d *= 2
      if (d > 9) d -= 9
    }
    suma += d
  }

  const verificador = (10 - (suma % 10)) % 10
  return verificador === Number(cedula[9])
}
