package com.vita.entrenamiento;

import com.vita.entrenamiento.datos.EntrenamientoDatos.*;
import java.time.LocalDate;
import java.util.List;

public interface ServicioEntrenamiento {
    List<DiaDto> program();
    SesionDto sesion(String codigoUsuario, LocalDate fecha);
    SesionDto toggleDone(String codigoUsuario, SolicitudAlternarHecho request);
    SesionDto guardarSeries(String codigoUsuario, SolicitudGuardarSeries request);
    void move(String codigoUsuario, SolicitudMover request);
    List<SerieCargaDto> loads(String codigoUsuario);
    String plannedDiaId(String codigoUsuario, LocalDate fecha);
    long completedSessions(String codigoUsuario, LocalDate from, LocalDate to);
    boolean doneActivo(String codigoUsuario, LocalDate fecha);
}
