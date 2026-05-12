package com.ejemplo.cookies.model;

import java.util.UUID;

public class Usuario {

    public enum Rol {
        ADMIN, USER
    }

    private final String id;
    private String username;
    private String password;
    private Rol rol;
    private String nombre;

    public Usuario() {
        this.id = UUID.randomUUID().toString();
    }

    public Usuario(String username, String password, Rol rol, String nombre) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.nombre = nombre;
    }

    // Getters y Setters
    public String getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean esAdmin() {
        return Rol.ADMIN.equals(this.rol);
    }
}
