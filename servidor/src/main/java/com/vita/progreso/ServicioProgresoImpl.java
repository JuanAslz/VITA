package com.vita.progreso;

import com.vita.comun.ExcepcionNoEncontrado;
import com.vita.perfil.Perfil;
import com.vita.perfil.ServicioPerfil;
import com.vita.progreso.datos.ProgresoDatos.*;
import com.vita.entrenamiento.ServicioEntrenamiento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioProgresoImpl implements ServicioProgreso {

    private final RepositorioProgreso repositorio;
    private final ServicioPerfil servicioPerfil;
    private final ServicioEntrenamiento servicioEntrenamiento;

    public ServicioProgresoImpl(RepositorioProgreso repositorio, ServicioPerfil servicioPerfil,
                               ServicioEntrenamiento servicioEntrenamiento) {
        this.repositorio = repositorio;
        this.servicioPerfil = servicioPerfil;
        this.servicioEntrenamiento = servicioEntrenamiento;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PesoDto> weights(String codigoUsuario) {
        return repositorio.findByCodigoUsuarioOrderByFechaAsc(codigoUsuario).stream()
                .map(w -> new PesoDto(w.getId(), w.getFecha(), w.getKg())).toList();
    }

    @Override
    @Transactional
    public PesoDto addWeight(String codigoUsuario, SolicitudAgregarPeso r) {
        if (r.kg() <= 0) throw new IllegalArgumentException("El peso debe ser mayor que 0");
        RegistroPeso e = repositorio.findByCodigoUsuarioAndFecha(codigoUsuario, r.fecha())
                .orElseGet(() -> new RegistroPeso(codigoUsuario, r.fecha(), r.kg()));
        e.setKg(r.kg());
        RegistroPeso saved = repositorio.save(e);

        // mantener el peso actual del perfil sincronizado con el último registro
        List<RegistroPeso> all = repositorio.findByCodigoUsuarioOrderByFechaAsc(codigoUsuario);
        if (!all.isEmpty()) {
            Perfil p = servicioPerfil.getOrCreateEntity(codigoUsuario);
            p.setPesoKg(all.get(all.size() - 1).getKg());
        }
        return new PesoDto(saved.getId(), saved.getFecha(), saved.getKg());
    }

    @Override
    @Transactional
    public void deleteWeight(String codigoUsuario, Long id) {
        RegistroPeso e = repositorio.findById(id)
                .filter(x -> x.getCodigoUsuario().equals(codigoUsuario))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Registro de peso no encontrado"));
        repositorio.delete(e);
    }

    @Override
    @Transactional
    public ResumenProgresoDto overview(String codigoUsuario) {
        List<RegistroPeso> pesos = repositorio.findByCodigoUsuarioOrderByFechaAsc(codigoUsuario);
        Double actual = null; LocalDate fechaActual = null;
        if (!pesos.isEmpty()) {
            RegistroPeso last = pesos.get(pesos.size() - 1);
            actual = last.getKg(); fechaActual = last.getFecha();
        }
        Perfil p = servicioPerfil.getOrCreateEntity(codigoUsuario);
        Double meta = p.getMetaKg();
        Double aLaMeta = (actual != null && meta != null) ? Math.round((actual - meta) * 10) / 10.0 : null;

        LocalDate hoy = LocalDate.now();
        long sesiones = servicioEntrenamiento.completedSessions(codigoUsuario, hoy.minusDays(27), hoy);

        List<PesoDto> pesosDto = pesos.stream()
                .map(w -> new PesoDto(w.getId(), w.getFecha(), w.getKg())).toList();
        return new ResumenProgresoDto(actual, fechaActual, meta, aLaMeta, sesiones, pesosDto, servicioEntrenamiento.loads(codigoUsuario));
    }
}
