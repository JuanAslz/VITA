package com.vita.perfil;

import com.vita.perfil.datos.PerfilDto;
import com.vita.perfil.datos.SolicitudActualizarPerfil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioPerfilImpl implements ServicioPerfil {

    private final RepositorioPerfil repositorio;
    private final CalculadoraTdee calculadora;

    public ServicioPerfilImpl(RepositorioPerfil repositorio, CalculadoraTdee calculadora) {
        this.repositorio = repositorio;
        this.calculadora = calculadora;
    }

    @Override
    @Transactional
    public Perfil getOrCreateEntity(String codigoUsuario) {
        return repositorio.findByCodigoUsuario(codigoUsuario).orElseGet(() -> repositorio.save(defaultProfile(codigoUsuario)));
    }

    @Override
    @Transactional
    public PerfilDto get(String codigoUsuario) {
        return toDto(repositorio.findByCodigoUsuario(codigoUsuario).orElseGet(() -> repositorio.save(defaultProfile(codigoUsuario))));
    }

    @Override
    @Transactional
    public void createEmpty(String codigoUsuario, String nombre) {
        Perfil p = new Perfil(codigoUsuario);
        p.setNombre(nombre);
        p.setMetaAguaMl(2500);
        p.setConfirmado(false);
        repositorio.save(p);
    }

    @Override
    @Transactional
    public PerfilDto update(String codigoUsuario, SolicitudActualizarPerfil r) {
        Perfil p = getOrCreateEntity(codigoUsuario);
        if (r.getNombre() != null) p.setNombre(r.getNombre());
        if (r.getSexo() != null) p.setSexo(r.getSexo());
        if (r.getActividad() != null) p.setActividad(r.getActividad());
        if (r.getEdad() != null) p.setEdad(r.getEdad());
        if (r.getAlturaCm() != null) p.setAlturaCm(r.getAlturaCm());
        if (r.getPesoKg() != null) p.setPesoKg(r.getPesoKg());
        if (r.getMetaKg() != null) p.setMetaKg(r.getMetaKg());
        if (r.getMetaAguaMl() != null) p.setMetaAguaMl(r.getMetaAguaMl());
        if (r.getConfirmado() != null) p.setConfirmado(r.getConfirmado());
        return toDto(repositorio.save(p));
    }

    private PerfilDto toDto(Perfil p) {
        int[] tdee = calculadora.tdee(p);
        Integer mant = tdee != null ? tdee[0] : null;
        Integer def = tdee != null ? tdee[1] : null;
        return PerfilDto.from(p, mant, def, calculadora.imc(p));
    }

    /** Perfil inicial genérico (el usuario lo completa en la bienvenida). */
    private Perfil defaultProfile(String codigoUsuario) {
        Perfil p = new Perfil(codigoUsuario);
        p.setNombre("Usuario");
        p.setSexo("h");
        p.setActividad("moderada");
        p.setEdad(19);
        p.setAlturaCm(185);
        p.setPesoKg(87.0);
        p.setMetaKg(75.0);
        p.setMetaAguaMl(2500);
        p.setConfirmado(false);
        return p;
    }
}
