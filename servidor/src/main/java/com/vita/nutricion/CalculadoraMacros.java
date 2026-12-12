package com.vita.nutricion;

import com.vita.alimento.modelo.Alimento;
import com.vita.alimento.repositorio.RepositorioAlimento;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Suma de macros a partir de ingredientes (gramos × valor por 100 g). Responsabilidad única. */
@Component
public class CalculadoraMacros {

    public record Macros(int kcal, double proteina, double carbohidratos, double grasa) { }

    private final RepositorioAlimento repositorioAlimento;

    public CalculadoraMacros(RepositorioAlimento repositorioAlimento) {
        this.repositorioAlimento = repositorioAlimento;
    }

    public Macros fromIngredients(List<IngredienteReceta> ingredientes) {
        Map<Long, Alimento> alimentos = repositorioAlimento.listarTodos().stream()
                .collect(Collectors.toMap(Alimento::getId, Function.identity()));
        double k = 0, p = 0, c = 0, g = 0;
        for (IngredienteReceta i : ingredientes) {
            Alimento a = i.getAlimentoId() != null ? alimentos.get(i.getAlimentoId()) : null;
            if (a == null) continue;
            double q = i.getGramos() / 100.0;
            k += a.getKcal().doubleValue() * q;
            p += a.getProteina().doubleValue() * q;
            c += a.getCarbohidratos().doubleValue() * q;
            g += a.getGrasa().doubleValue() * q;
        }
        return new Macros((int) Math.round(k), redondear(p), redondear(c), redondear(g));
    }

    private double redondear(double v) { return Math.round(v * 10) / 10.0; }
}
