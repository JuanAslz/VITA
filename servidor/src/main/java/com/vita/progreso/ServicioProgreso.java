package com.vita.progreso;

import com.vita.progreso.datos.ProgresoDatos.*;
import java.util.List;

public interface ServicioProgreso {
    List<PesoDto> weights(String codigoUsuario);
    PesoDto addWeight(String codigoUsuario, SolicitudAgregarPeso request);
    void deleteWeight(String codigoUsuario, Long id);
    ResumenProgresoDto overview(String codigoUsuario);
}
