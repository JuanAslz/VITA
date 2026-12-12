package com.vita.alimento.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.math.BigDecimal;

/**
 * Alimento tal como viaja en el XML del SOAP (entrada de registrar y salida de consultar).
 * La categoría se envía por su código de 3 letras (PRO, CAR, FRU...), que es lo que conoce el sistema externo.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "alimento", propOrder = {"codigo", "nombre", "categoria", "kcal", "proteina",
        "carbohidratos", "grasa", "precioReferencial", "origen"})
public class AlimentoSoap {

    @XmlElement(required = true) private String codigo;
    @XmlElement(required = true) private String nombre;
    @XmlElement(required = true) private String categoria;
    @XmlElement(required = true) private BigDecimal kcal;
    @XmlElement(required = true) private BigDecimal proteina;
    @XmlElement(required = true) private BigDecimal carbohidratos;
    @XmlElement(required = true) private BigDecimal grasa;
    @XmlElement(required = true) private BigDecimal precioReferencial;
    private String origen;

    public AlimentoSoap() { }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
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
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
}
