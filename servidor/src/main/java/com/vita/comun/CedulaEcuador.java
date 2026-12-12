package com.vita.comun;

/**
 * Validación de cédula ecuatoriana (10 dígitos, algoritmo de módulo 10).
 *
 * 1. Debe tener 10 dígitos.
 * 2. Los dos primeros dígitos son la provincia: 01–24, o 30 (ecuatorianos en el exterior).
 * 3. Se suman los dígitos de posición impar (1.º, 3.º, 5.º, 7.º y 9.º) multiplicados por 2;
 *    si el resultado es mayor que 9 se le restan 9.
 * 4. Se suman los dígitos de posición par (2.º, 4.º, 6.º y 8.º).
 * 5. El dígito verificador es 10 − (suma total % 10); si da 10, es 0.
 * 6. Debe coincidir con el último dígito de la cédula.
 */
public final class CedulaEcuador {

    private CedulaEcuador() { }

    public static boolean esValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;

        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) return false;

        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = cedula.charAt(i) - '0';
            if (i % 2 == 0) {            // posiciones impares (1.ª, 3.ª…) en lenguaje humano
                d *= 2;
                if (d > 9) d -= 9;
            }
            suma += d;
        }

        int verificador = (10 - (suma % 10)) % 10;
        return verificador == cedula.charAt(9) - '0';
    }
}
