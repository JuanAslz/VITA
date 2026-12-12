package com.vita.foto.datos;

import java.util.List;

public final class FotoDatos {
    private FotoDatos() { }

    public record SolicitudAnalizar(String imagen, String tipoMime) { }

    public record EstimacionAlimento(String nombre, double g, double kcal, double proteina, double carbohidratos, double grasa) { }

    public record RespuestaAnalisis(List<EstimacionAlimento> items) { }
}
