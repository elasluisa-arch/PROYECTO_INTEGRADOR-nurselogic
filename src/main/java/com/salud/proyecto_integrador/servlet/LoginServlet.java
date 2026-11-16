package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.UsuarioDAO;
import com.salud.proyecto_integrador.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Si ya tiene sesión activa, redirige al dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("usuarioLogueado") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String nombreUsuario = req.getParameter("usuario");
        String password      = req.getParameter("password");

        // ── Campos vacíos ──────────────────────────────────────
        if (nombreUsuario == null || nombreUsuario.isBlank() ||
            password == null || password.isBlank()) {
            req.setAttribute("error", "Por favor complete todos los campos.");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(nombreUsuario.trim(), password);

            if (usuario == null) {
                // ── Contraseña incorrecta: buscar cuántos intentos quedan ──
                Usuario u = usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim());
                int intentosUsados  = (u != null) ? u.getIntentosFallidos() : 0;
                int intentosRestantes = Math.max(0, 3 - intentosUsados);

                if (intentosUsados >= 2) {
                    // Último intento o ya bloqueado
                    req.setAttribute("error",
                        "❌ Contraseña incorrecta. Este es su último intento. " +
                        "La cuenta se bloqueará en el siguiente fallo.");
                    req.setAttribute("mostrarRecuperar", true);
                } else {
                    req.setAttribute("error",
                        "❌ Usuario o contraseña incorrectos. " +
                        "Le quedan " + intentosRestantes + " intento(s).");
                }
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            // ── Login exitoso ──────────────────────────────────
            HttpSession session = req.getSession(true);
            session.setAttribute("usuarioLogueado", usuario);
            session.setAttribute("nombreUsuario",   usuario.getNombreCompleto());
            session.setAttribute("rol",             usuario.getPerfil().getNombrePerfil());
            session.setMaxInactiveInterval(60 * 30); // 30 minutos

            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } catch (UsuarioDAO.CuentaBloqueadaException e) {
            // ── Cuenta bloqueada ───────────────────────────────
            req.setAttribute("cuentaBloqueada", true);
            req.setAttribute("error", e.getMessage());
            req.setAttribute("mostrarRecuperar", true);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("error", "Error de conexión: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}
