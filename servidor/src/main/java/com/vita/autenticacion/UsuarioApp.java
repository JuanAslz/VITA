package com.vita.autenticacion;

import jakarta.persistence.*;

/** Usuario de la app. Su codigoUsuario es la clave con la que se guardan sus datos. */
@Entity
@Table(name = "usuario_app")
public class UsuarioApp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String usuario;

    @Column(name = "hash_contrasena", nullable = false, length = 300)
    private String hashContrasena;

    @Column(name = "codigo_usuario", nullable = false, unique = true)
    private String codigoUsuario;

    private String nombre;

    @Column(unique = true, length = 10)
    private String cedula;

    @Column(nullable = false)
    private String rol = "USUARIO";

    public UsuarioApp() { }

    public UsuarioApp(String usuario, String hashContrasena, String codigoUsuario, String nombre) {
        this.usuario = usuario;
        this.hashContrasena = hashContrasena;
        this.codigoUsuario = codigoUsuario;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }
    public String getCodigoUsuario() { return codigoUsuario; }
    public String getNombre() { return nombre; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
