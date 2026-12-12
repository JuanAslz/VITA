package com.vita.agua;

import com.vita.agua.datos.AguaDatos.*;
import java.time.LocalDate;
import java.util.List;

public interface ServicioAgua {
    AguaDiaDto getDay(String codigoUsuario, LocalDate fecha);
    AguaDiaDto add(String codigoUsuario, SolicitudAgregarAgua request);
    void delete(String codigoUsuario, Long id);
    int totalActivo(String codigoUsuario, LocalDate fecha);
}
