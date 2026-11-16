package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.UsuarioDAO;
import com.salud.proyecto_integrador.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final com.salud.proyecto_integrador.dao.PerfilDAO perfilDAO = new com.salud.proyecto_integrador.dao.PerfilDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {

            case "nuevo" -> {
                req.setAttribute("perfiles", perfilDAO.listarActivos());
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
            }

            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Usuario u = usuarioDAO.buscarPorId(id);
                if (u == null) { resp.sendRedirect(req.getContextPath() + "/usuarios"); return; }
                req.setAttribute("usuario", u);
                req.setAttribute("perfiles", perfilDAO.listarActivos());
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
            }

            case "inactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Usuario logueado = (Usuario) req.getSession().getAttribute("usuarioLogueado");
                if (logueado != null && logueado.getIdUsuario().equals(id)) {
                    req.getSession().setAttribute("flashError", "No puedes inactivar tu propia cuenta.");
                } else {
                    usuarioDAO.eliminarLogico(id);
                    req.getSession().setAttribute("flash", "✅ Usuario inactivado correctamente.");
                }
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            }

            case "eliminar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Usuario logueado = (Usuario) req.getSession().getAttribute("usuarioLogueado");
                if (logueado != null && logueado.getIdUsuario().equals(id)) {
                    req.getSession().setAttribute("flashError", "No puedes eliminar tu propia cuenta.");
                } else {
                    try {
                        usuarioDAO.eliminar(id);
                        req.getSession().setAttribute("flash", "✅ Usuario eliminado correctamente.");
                    } catch (Exception e) {
                        req.getSession().setAttribute("flashError",
                                "No se pudo eliminar el usuario. Puede tener registros asociados en el sistema.");
                    }
                }
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            }

            case "reactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                usuarioDAO.reactivar(id);
                req.getSession().setAttribute("flash", "✅ Usuario reactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            }

            case "desbloquear" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                usuarioDAO.desbloquear(id);
                req.getSession().setAttribute("flash", "✅ Cuenta desbloqueada. El usuario puede volver a iniciar sesión.");
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            }

            case "resetPassword" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                usuarioDAO.resetearPassword(id, "Temporal123");
                req.getSession().setAttribute("flash",
                        "✅ Contraseña restablecida. Nueva contraseña temporal: Temporal123 (pedir al usuario que la cambie)");
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            }

            case "verificarUsuario" -> {
                String username = req.getParameter("usuario");
                String idStr = req.getParameter("idUsuario");
                Integer excludeId = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;

                boolean existe = username != null && !username.isBlank()
                        && usuarioDAO.existeUsuario(username.trim(), excludeId);

                resp.setContentType("application/json;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.print("{\"existe\":" + existe + "}");
                out.flush();
            }

            default -> {
                req.setAttribute("usuarios", usuarioDAO.listarTodos());
                req.getRequestDispatcher("/WEB-INF/views/usuarios/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action   = req.getParameter("action");
        String idStr    = req.getParameter("idUsuario");
        String password = req.getParameter("password");
        String username = req.getParameter("usuario") != null ? req.getParameter("usuario").trim() : "";

        Integer idPerfil = Integer.parseInt(req.getParameter("idPerfil"));
        com.salud.proyecto_integrador.model.Perfil perfil = perfilDAO.buscarPorId(idPerfil);

        if ("actualizar".equals(action)) {
            Integer id = Integer.parseInt(idStr);
            Usuario u = usuarioDAO.buscarPorId(id);
            if (u == null) { resp.sendRedirect(req.getContextPath() + "/usuarios"); return; }

            if (usuarioDAO.existeUsuario(username, id)) {
                req.setAttribute("error", "⚠ El nombre de usuario '" + username + "' ya está en uso.");
                req.setAttribute("usuario", u);
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
                return;
            }

            u.setNombreCompleto(req.getParameter("nombreCompleto"));
            u.setUsuario(username);
            u.setPerfil(perfil);
            u.setEstado(req.getParameter("estado"));

            if (password != null && !password.isBlank()) {
                u.setPasswordHash(UsuarioDAO.hashSHA256(password));
            }

            try {
                usuarioDAO.actualizar(u);
                req.getSession().setAttribute("flash", "✅ Usuario actualizado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            } catch (Exception e) {
                req.setAttribute("error", "Error al actualizar: " + e.getMessage());
                req.setAttribute("usuario", u);
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
            }

        } else {
            if (password == null || password.isBlank()) {
                req.setAttribute("error", "⚠ La contraseña es obligatoria para un nuevo usuario.");
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
                return;
            }
            if (usuarioDAO.existeUsuario(username, null)) {
                req.setAttribute("error", "⚠ El nombre de usuario '" + username + "' ya está registrado.");
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
                return;
            }

            Usuario u = new Usuario();
            u.setNombreCompleto(req.getParameter("nombreCompleto"));
            u.setUsuario(username);
            u.setPasswordHash(UsuarioDAO.hashSHA256(password));
            u.setPerfil(perfil);
            u.setEstado("ACTIVO");

            try {
                usuarioDAO.guardar(u);
                req.getSession().setAttribute("flash", "✅ Usuario '" + username + "' creado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/usuarios");
            } catch (Exception e) {
                req.setAttribute("error", "Error al crear usuario: " + e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/usuarios/formulario.jsp").forward(req, resp);
            }
        }
    }
}