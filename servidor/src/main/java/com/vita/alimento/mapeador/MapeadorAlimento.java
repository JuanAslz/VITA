package com.vita.alimento.mapeador;

import com.vita.alimento.datos.RespuestaAlimento;
import com.vita.alimento.datos.RespuestaCategoria;
import com.vita.alimento.datos.SolicitudAlimento;
import com.vita.alimento.modelo.Alimento;
import com.vita.alimento.modelo.Categoria;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;

/** Convierte entre DTO y modelo. Así la entidad nunca sale ni entra directo por la API. */
@Component
public class MapeadorAlimento {

    public Alimento aModelo(SolicitudAlimento s) {
        Alimento a = new Alimento();
        copiar(s, a);
        return a;
    }

    public void copiar(SolicitudAlimento s, Alimento a) {
        a.setCodigo(s.codigo().trim().toUpperCase());
        a.setNombre(s.nombre().trim());
        a.setCategoriaId(s.categoriaId());
        a.setKcal(s.kcal().setScale(1, RoundingMode.HALF_UP));
        a.setProteina(s.proteina().setScale(1, RoundingMode.HALF_UP));
        a.setCarbohidratos(s.carbohidratos().setScale(1, RoundingMode.HALF_UP));
        a.setGrasa(s.grasa().setScale(1, RoundingMode.HALF_UP));
        a.setPrecioReferencial(s.precioReferencial().setScale(2, RoundingMode.HALF_UP));
    }

    public RespuestaAlimento aRespuesta(Alimento a) {
        return new RespuestaAlimento(a.getId(), a.getCodigo(), a.getNombre(), a.getCategoriaId(),
                a.getCategoriaNombre(), a.getKcal(), a.getProteina(), a.getCarbohidratos(), a.getGrasa(),
                a.getPrecioReferencial(), a.getOrigen().name(), a.getCreadoEn(), a.getActualizadoEn());
    }

    public RespuestaCategoria aRespuesta(Categoria c) {
        return new RespuestaCategoria(c.getId(), c.getCodigo(), c.getNombre());
    }
}
