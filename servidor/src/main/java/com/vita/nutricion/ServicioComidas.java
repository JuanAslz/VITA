package com.vita.nutricion;

import com.vita.nutricion.datos.ComidaDatos.*;
import java.time.LocalDate;
import java.util.List;

public interface ServicioComidas {
    List<RanuraComidaDto> getSlots(String codigoUsuario);
    List<RanuraComidaDto> updateSlots(String codigoUsuario, SolicitudActualizarRanuras request);
    List<RegistroComidaDto> getLogs(String codigoUsuario, LocalDate fecha);
    RegistroComidaDto add(String codigoUsuario, SolicitudCrearComida request);
    void delete(String codigoUsuario, Long id);
    ResumenNutricionDto summary(String codigoUsuario, LocalDate fecha);
    boolean isRegistrada(String codigoUsuario, LocalDate fecha, String claveRanura);
}
