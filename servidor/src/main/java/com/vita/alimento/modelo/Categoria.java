package com.vita.alimento.modelo;

/** Categoría de alimento (tabla categoria_alimento). Es la tabla relacionada del CRUD. */
public class Categoria {

    private Long id;
    private String codigo;
    private String nombre;

    public Categoria() { }

    public Categoria(Long id, String codigo, String nombre) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
