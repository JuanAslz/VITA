package com.vita.agua;

import com.vita.comun.ExcepcionNoEncontrado;
import com.vita.agua.datos.AguaDatos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioAguaImpl implements ServicioAgua {

    private final RepositorioAgua repositorio;

    public ServicioAguaImpl(RepositorioAgua repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public AguaDiaDto getDay(String codigoUsuario, LocalDate fecha) {
        return toDay(codigoUsuario, fecha);
    }

    @Override
    @Transactional
    public AguaDiaDto add(String codigoUsuario, SolicitudAgregarAgua r) {
        repositorio.save(new RegistroAgua(codigoUsuario, r.fecha(), r.ml(), r.hora()));
        return toDay(codigoUsuario, r.fecha());
    }

    @Override
    @Transactional
    public void delete(String codigoUsuario, Long id) {
        RegistroAgua e = repositorio.findById(id)
                .filter(x -> x.getCodigoUsuario().equals(codigoUsuario))
                .orElseThrow(() -> new ExcepcionNoEncontrado("Registro de agua no encontrado"));
        repositorio.delete(e);
    }

    @Override
    @Transactional(readOnly = true)
    public int totalActivo(String codigoUsuario, LocalDate fecha) {
        return repositorio.findByCodigoUsuarioAndFechaOrderByIdAsc(codigoUsuario, fecha)
                .stream().mapToInt(RegistroAgua::getMl).sum();
    }

    private AguaDiaDto toDay(String codigoUsuario, LocalDate fecha) {
        List<RegistroAgua> entries = repositorio.findByCodigoUsuarioAndFechaOrderByIdAsc(codigoUsuario, fecha);
        int total = entries.stream().mapToInt(RegistroAgua::getMl).sum();
        List<EntradaDto> dto = entries.stream().map(e -> new EntradaDto(e.getId(), e.getMl(), e.getHora())).toList();
        return new AguaDiaDto(fecha, total, dto);
    }
}
