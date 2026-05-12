package com.ejemplo.cookies.service;

import com.ejemplo.cookies.model.Usuario;
import com.ejemplo.cookies.model.Usuario.Rol;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SesionService {

    // Sesiones activas: sessionId -> Usuario
    private final Map<String, Usuario> sesionesActivas = new ConcurrentHashMap<>();

    // Base de datos simulada de usuarios con roles (mutable para permitir registro)
    private final Map<String, Usuario> usuariosDB = new ConcurrentHashMap<>(Map.of(
        "admin",  new Usuario("admin",  "admin123", Rol.ADMIN, "Administrador"),
        "juan",   new Usuario("juan",   "juan123",  Rol.USER,  "Juan Pérez"),
        "maria",  new Usuario("maria",  "maria123", Rol.USER,  "María García"),
        "carlos", new Usuario("carlos", "carlos123",Rol.ADMIN, "Carlos López")
    ));

    /**
     * Valida credenciales y crea una sesión activa.
     * @return sessionId si el login fue exitoso, null si las credenciales son incorrectas
     */
    public String crearSesion(String username, String password) {
        if (username == null || password == null) return null;

        Usuario usuario = usuariosDB.get(username.toLowerCase());
        if (usuario != null && usuario.getPassword().equals(password)) {
            String sessionId = UUID.randomUUID().toString();
            sesionesActivas.put(sessionId, usuario);
            System.out.println("✅ Sesión creada | usuario: " + username + " | rol: " + usuario.getRol());
            return sessionId;
        }
        System.out.println("❌ Login fallido para: " + username);
        return null;
    }

    /**
     * Obtiene el usuario completo (con rol) a partir de un sessionId.
     */
    public Usuario obtenerUsuario(String sessionId) {
        if (sessionId == null) return null;
        return sesionesActivas.get(sessionId);
    }

    /**
     * Elimina la sesión del servidor.
     */
    public void eliminarSesion(String sessionId) {
        Usuario u = sesionesActivas.remove(sessionId);
        if (u != null) System.out.println("🚪 Sesión cerrada: " + u.getUsername());
    }

    /**
     * Registra un nuevo usuario con rol USER.
     * @return true si se registró correctamente, false si el username ya existe
     */
    public boolean registrarUsuario(String username, String password, String nombre) {
        if (username == null || password == null || nombre == null) return false;
        String key = username.toLowerCase();
        if (usuariosDB.containsKey(key)) return false;
        usuariosDB.put(key, new Usuario(key, password, Rol.USER, nombre));
        System.out.println("✅ Nuevo usuario registrado: " + key);
        return true;
    }

    public boolean existeUsuario(String username) {
        if (username == null) return false;
        return usuariosDB.containsKey(username.toLowerCase());
    }

    public int totalSesionesActivas() {
        return sesionesActivas.size();
    }

    public int totalUsuarios() {
        return usuariosDB.size();
    }
}
