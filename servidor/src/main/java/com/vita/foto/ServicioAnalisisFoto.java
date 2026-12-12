package com.vita.foto;

import com.vita.foto.datos.FotoDatos.SolicitudAnalizar;
import com.vita.foto.datos.FotoDatos.RespuestaAnalisis;

/**
 * Abstracción del análisis de foto (SOLID: el controlador depende de esta interfaz).
 * Implementaciones: Gemini (por defecto, gratis) y Claude. Se elige con IA_PROVEEDOR.
 */
public interface ServicioAnalisisFoto {
    boolean isConfigured();
    String proveedor();
    RespuestaAnalisis analyze(SolicitudAnalizar request);
}
