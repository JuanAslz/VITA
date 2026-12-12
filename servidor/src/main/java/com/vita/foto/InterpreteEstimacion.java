package com.vita.foto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vita.foto.datos.FotoDatos.EstimacionAlimento;
import com.vita.foto.datos.FotoDatos.RespuestaAnalisis;

import java.util.ArrayList;
import java.util.List;

/** Prompt común y lectura del JSON que devuelve cualquier proveedor de IA (Gemini o Claude). */
final class InterpreteEstimacion {

    private InterpreteEstimacion() { }

    static final String PROMPT = """
            Eres un nutricionista. Observa la foto del plato y estima qué alimentos hay y su porción en gramos.
            Devuelve SOLO un JSON válido, sin texto adicional, con esta forma:
            {"items":[{"nombre":"string en español","g":number,"kcal":number,"proteina":number,"carbohidratos":number,"grasa":number}]}
            donde kcal, proteina, carbohidratos y grasa son valores POR 100 g del alimento (no de la porción).
            Usa valores de referencia tipo USDA. Incluye 1 a 6 alimentos. Si no se ve comida, devuelve {"items":[]}.""";

    /** Extrae el primer objeto JSON del texto y lo convierte en estimaciones, acotando valores absurdos. */
    static RespuestaAnalisis leer(String texto, ObjectMapper mapeador) throws Exception {
        List<EstimacionAlimento> items = new ArrayList<>();
        int a = texto.indexOf('{'), b = texto.lastIndexOf('}');
        if (a >= 0 && b > a) {
            JsonNode datos = mapeador.readTree(texto.substring(a, b + 1));
            for (JsonNode n : datos.path("items")) {
                items.add(new EstimacionAlimento(
                        n.path("nombre").asText("alimento"),
                        acotar(n.path("g").asDouble(100), 1, 2000),
                        acotar(n.path("kcal").asDouble(0), 0, 900),
                        acotar(n.path("proteina").asDouble(0), 0, 100),
                        acotar(n.path("carbohidratos").asDouble(0), 0, 100),
                        acotar(n.path("grasa").asDouble(0), 0, 100)));
            }
        }
        return new RespuestaAnalisis(items);
    }

    private static double acotar(double v, double min, double max) {
        return Math.round(Math.max(min, Math.min(max, v)) * 10) / 10.0;
    }
}
