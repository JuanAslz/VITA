package com.vita.perfil;

import org.springframework.stereotype.Component;

/**
 * Cálculo de gasto energético (Mifflin-St Jeor) e IMC.
 * Responsabilidad única: fórmulas, sin acceso a datos ni HTTP.
 */
@Component
public class CalculadoraTdee {

    /** Devuelve [mantener, deficit] en kcal, o null si faltan datos. */
    public int[] tdee(Perfil p) {
        if (p.getEdad() == null || p.getAlturaCm() == null || p.getPesoKg() == null || p.getSexo() == null) {
            return null;
        }
        double bmr = 10 * p.getPesoKg() + 6.25 * p.getAlturaCm() - 5 * p.getEdad()
                + ("m".equalsIgnoreCase(p.getSexo()) ? -161 : 5);
        double factor = switch (p.getActividad() == null ? "moderada" : p.getActividad()) {
            case "sedentaria" -> 1.2;
            case "ligera" -> 1.375;
            case "alta" -> 1.725;
            case "muy-alta" -> 1.9;
            default -> 1.55;
        };
        int mant = (int) Math.round(bmr * factor / 10) * 10;
        int deficit = (int) Math.round((mant - 500) / 10.0) * 10;
        return new int[]{mant, deficit};
    }

    public Double imc(Perfil p) {
        if (p.getPesoKg() == null || p.getAlturaCm() == null || p.getAlturaCm() == 0) return null;
        double m = p.getAlturaCm() / 100.0;
        return Math.round(p.getPesoKg() / (m * m) * 10) / 10.0;
    }
}
