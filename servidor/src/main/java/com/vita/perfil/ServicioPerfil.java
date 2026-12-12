package com.vita.perfil;

import com.vita.perfil.datos.PerfilDto;
import com.vita.perfil.datos.SolicitudActualizarPerfil;

/** Contrato del dominio perfil (SOLID: se depende de la abstracción, no de la implementación). */
public interface ServicioPerfil {
    PerfilDto get(String codigoUsuario);
    PerfilDto update(String codigoUsuario, SolicitudActualizarPerfil request);
    Perfil getOrCreateEntity(String codigoUsuario);
    /** Crea un perfil vacío para una cuenta nueva (sin datos de otra persona). */
    void createEmpty(String codigoUsuario, String nombre);
}
