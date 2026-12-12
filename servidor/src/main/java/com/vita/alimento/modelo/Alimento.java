package com.vita.alimento.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Alimento del catálogo (tabla alimento). JavaBean: constructor vacío, getters y setters.
 * Los valores nutricionales son por cada 100 g.
 */
public class Alimento {

    private Long id;
    private String codigo;
    private String nombre;
    private Long categoriaId;
    private String categoriaNombre;   // viene del JOIN con categoria_alimento
    private BigDecimal kcal;
    private BigDecimal proteina;
    private BigDecimal carbohidratos;
    private BigDecimal grasa;
    private BigDecimal precioReferencial;
    private Origen origen;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    public Alimento() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
    public BigDecimal getKcal() { return kcal; }
    public void setKcal(BigDecimal kcal) { this.kcal = kcal; }
    public BigDecimal getProteina() { return proteina; }
    public void setProteina(BigDecimal proteina) { this.proteina = proteina; }
    public BigDecimal getCarbohidratos() { return carbohidratos; }
    public void setCarbohidratos(BigDecimal carbohidratos) { this.carbohidratos = carbohidratos; }
    public BigDecimal getGrasa() { return grasa; }
    public void setGrasa(BigDecimal grasa) { this.grasa = grasa; }
    public BigDecimal getPrecioReferencial() { return precioReferencial; }
    public void setPrecioReferencial(BigDecimal precioReferencial) { this.precioReferencial = precioReferencial; }
    public Origen getOrigen() { return origen; }
    public void setOrigen(Origen origen) { this.origen = origen; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
