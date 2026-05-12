package com.ejemplo.cookies.controller;

import com.ejemplo.cookies.model.Usuario;
import com.ejemplo.cookies.service.SesionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private SesionService sesionService;

    private static final String COOKIE_NAME = "SESSION_ID";

    // -------------------------------------------------------
    // Método utilitario: obtiene el usuario de la cookie
    // -------------------------------------------------------
    private Usuario getUsuarioActual(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (COOKIE_NAME.equals(c.getName())) {
                return sesionService.obtenerUsuario(c.getValue());
            }
        }
        return null;
    }

    private String getSessionId(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (COOKIE_NAME.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    // -------------------------------------------------------
    // GET / → redirige al dashboard o al login
    // -------------------------------------------------------
    @GetMapping("/")
    public String index(HttpServletRequest request) {
        Usuario usuario = getUsuarioActual(request);
        if (usuario == null) return "redirect:/login";
        return usuario.esAdmin() ? "redirect:/admin/dashboard" : "redirect:/user/dashboard";
    }

    // -------------------------------------------------------
    // GET /login → muestra el formulario
    // -------------------------------------------------------
    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String registrado) {
        // Si ya tiene sesión, redirige
        if (getUsuarioActual(request) != null) return "redirect:/";
        if (error != null) model.addAttribute("error", "Usuario o contraseña incorrectos");
        if (registrado != null) model.addAttribute("success", "¡Cuenta creada! Ya puedes iniciar sesión.");
        return "login";
    }

    // -------------------------------------------------------
    // POST /login → procesa el formulario
    // -------------------------------------------------------
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username,
                                @RequestParam String password,
                                HttpServletResponse response) {

        String sessionId = sesionService.crearSesion(username, password);

        if (sessionId == null) {
            return "redirect:/login?error=true";
        }

        // Crear cookie de sesión
        Cookie cookie = new Cookie(COOKIE_NAME, sessionId);
        cookie.setHttpOnly(true);   // Protección XSS
        cookie.setSecure(false);    // true en producción con HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(-1);       // Cookie de sesión: vive mientras el navegador esté abierto
        response.addCookie(cookie);

        return "redirect:/";
    }

    // -------------------------------------------------------
    // POST /logout → cierra sesión
    // -------------------------------------------------------
    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        String sessionId = getSessionId(request);
        if (sessionId != null) {
            sesionService.eliminarSesion(sessionId);
            Cookie cookie = new Cookie(COOKIE_NAME, "");
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);
        }
        return "redirect:/login";
    }

    // -------------------------------------------------------
    // GET /user/dashboard → solo para ROL USER
    // -------------------------------------------------------
    @GetMapping("/user/dashboard")
    public String userDashboard(HttpServletRequest request, Model model) {
        Usuario usuario = getUsuarioActual(request);

        if (usuario == null) return "redirect:/login";
        if (usuario.esAdmin()) return "redirect:/admin/dashboard"; // redirige si es admin

        model.addAttribute("usuario", usuario);
        return "user-dashboard";
    }

    // -------------------------------------------------------
    // GET /admin/dashboard → solo para ROL ADMIN
    // -------------------------------------------------------
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpServletRequest request, Model model) {
        Usuario usuario = getUsuarioActual(request);

        if (usuario == null) return "redirect:/login";
        if (!usuario.esAdmin()) return "acceso-denegado"; // vista de error si no es admin

        model.addAttribute("usuario", usuario);
        model.addAttribute("sesionesActivas", sesionService.totalSesionesActivas());
        model.addAttribute("totalUsuarios", sesionService.totalUsuarios());
        return "admin-dashboard";
    }

    // -------------------------------------------------------
    // GET /admin/usuarios → panel de usuarios (solo ADMIN)
    // -------------------------------------------------------
    @GetMapping("/admin/usuarios")
    public String adminUsuarios(HttpServletRequest request, Model model) {
        Usuario usuario = getUsuarioActual(request);
        if (usuario == null) return "redirect:/login";
        if (!usuario.esAdmin()) return "acceso-denegado";

        model.addAttribute("usuario", usuario);
        return "admin-usuarios";
    }

    // -------------------------------------------------------
    // GET /registro → muestra el formulario de registro
    // -------------------------------------------------------
    @GetMapping("/registro")
    public String registroPage(HttpServletRequest request) {
        if (getUsuarioActual(request) != null) return "redirect:/";
        return "registro";
    }

    // -------------------------------------------------------
    // POST /registro → procesa el formulario de registro
    // -------------------------------------------------------
    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String username,
                                   @RequestParam String password,
                                   @RequestParam String nombre,
                                   Model model) {
        if (username.isBlank() || password.length() < 4 || nombre.isBlank()) {
            model.addAttribute("error", "Todos los campos son requeridos y la contraseña debe tener al menos 4 caracteres.");
            return "registro";
        }
        boolean ok = sesionService.registrarUsuario(username.trim(), password, nombre.trim());
        if (!ok) {
            model.addAttribute("error", "El nombre de usuario «" + username + "» ya está en uso. Elige otro.");
            return "registro";
        }
        return "redirect:/login?registrado=true";
    }

    // -------------------------------------------------------
    // GET /perfil → cualquier usuario autenticado
    // -------------------------------------------------------
    @GetMapping("/perfil")
    public String perfil(HttpServletRequest request, Model model) {
        Usuario usuario = getUsuarioActual(request);
        if (usuario == null) return "redirect:/login";

        model.addAttribute("usuario", usuario);
        return "perfil";
    }
}
