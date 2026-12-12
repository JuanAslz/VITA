package com.vita.perfil.datos;

import com.vita.perfil.Perfil;

/** Vista del perfil que recibe el frontend, con cálculos derivados. */
public class PerfilDto {
    public String nombre;
    public String sexo;
    public String actividad;
    public Integer edad;
    public Integer alturaCm;
    public Double pesoKg;
    public Double metaKg;
    public Integer metaAguaMl;
    public boolean confirmado;
    public Double imc;
    public Integer tdeeMantener;
    public Integer tdeeDeficit;
    public Integer proteinaMetaG;

    public static PerfilDto from(Perfil p, Integer mant, Integer deficit, Double imc) {
        PerfilDto d = new PerfilDto();
        d.nombre = p.getNombre();
        d.sexo = p.getSexo();
        d.actividad = p.getActividad();
        d.edad = p.getEdad();
        d.alturaCm = p.getAlturaCm();
        d.pesoKg = p.getPesoKg();
        d.metaKg = p.getMetaKg();
        d.metaAguaMl = p.getMetaAguaMl();
        d.confirmado = p.isConfirmado();
        d.imc = imc;
        d.tdeeMantener = mant;
        d.tdeeDeficit = deficit;
        d.proteinaMetaG = p.getPesoKg() != null ? (int) Math.round(p.getPesoKg() * 1.8) : null;
        return d;
    }
}
