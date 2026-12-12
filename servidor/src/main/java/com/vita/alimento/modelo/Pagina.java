package com.vita.alimento.modelo;

import java.util.List;

/** Una página de resultados y el total de registros (para la cabecera X-Total-Count). */
public record Pagina<T>(List<T> contenido, long total) { }
