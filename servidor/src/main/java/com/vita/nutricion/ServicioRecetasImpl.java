package com.vita.nutricion;

import com.vita.nutricion.datos.RecetaDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServicioRecetasImpl implements ServicioRecetas {

    private final RepositorioReceta repositorio;
    private final CalculadoraMacros calculadoraMacros;

    public ServicioRecetasImpl(RepositorioReceta repositorio, CalculadoraMacros calculadoraMacros) {
        this.repositorio = repositorio;
        this.calculadoraMacros = calculadoraMacros;
    }

    @Override
    public List<RecetaDto> all() {
        return repositorio.findAll().stream().map(this::toDto).toList();
    }

    private RecetaDto toDto(Receta r) {
        CalculadoraMacros.Macros m = calculadoraMacros.fromIngredients(r.getIngredientes());
        List<RecetaDto.Ingrediente> ing = r.getIngredientes().stream()
                .map(i -> new RecetaDto.Ingrediente(i.getAlimentoId(), i.getNombre(), i.getGramos(), i.getNota()))
                .toList();
        return new RecetaDto(r.getId(), r.getNombre(), r.getPorciones(),
                m.kcal(), m.proteina(), m.carbohidratos(), m.grasa(), ing);
    }
}
