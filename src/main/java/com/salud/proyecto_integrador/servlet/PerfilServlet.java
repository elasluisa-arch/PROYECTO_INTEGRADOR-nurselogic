package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.PerfilDAO;
import com.salud.proyecto_integrador.model.Perfil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "PerfilServlet", urlPatterns = {"/perfiles"})
public class PerfilServlet extends HttpServlet {

    private final PerfilDAO perfilDAO = new PerfilDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {
            case "nuevo" -> {
                req.getRequestDispatcher("/WEB-INF/views/perfiles/formulario.jsp").forward(req, resp);
            }
            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Perfil p = perfilDAO.buscarPorId(id);
                if (p == null) { resp.sendRedirect(req.getContextPath() + "/perfiles"); return; }
                req.setAttribute("perfil", p);
                req.getRequestDispatcher("/WEB-INF/views/perfiles/formulario.jsp").forward(req, resp);
            }
            case "inactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                perfilDAO.eliminarLogico(id);
                req.getSession().setAttribute("flash", "✅ Perfil inactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/perfiles");
            }
            case "reactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                perfilDAO.reactivar(id);
                req.getSession().setAttribute("flash", "✅ Perfil reactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/perfiles");
            }
            default -> { // listar
                req.setAttribute("perfilesList", perfilDAO.listarTodos());
                req.getRequestDispatcher("/WEB-INF/views/perfiles/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String nombre = req.getParameter("nombrePerfil") != null ? req.getParameter("nombrePerfil").trim() : "";

        if (nombre.isEmpty()) {
            req.setAttribute("error", "⚠ El nombre del perfil es obligatorio.");
            req.getRequestDispatcher("/WEB-INF/views/perfiles/formulario.jsp").forward(req, resp);
            return;
        }

        if ("actualizar".equals(action)) {
            Integer id = Integer.parseInt(req.getParameter("idPerfil"));
            Perfil p = perfilDAO.buscarPorId(id);
            if (p != null) {
                p.setNombrePerfil(nombre);
                p.setEstado(req.getParameter("estado"));
                perfilDAO.actualizar(p);
                req.getSession().setAttribute("flash", "✅ Perfil actualizado correctamente.");
            }
        } else {
            Perfil p = new Perfil();
            p.setNombrePerfil(nombre);
            p.setEstado("ACTIVO");
            perfilDAO.guardar(p);
            req.getSession().setAttribute("flash", "✅ Perfil creado correctamente.");
        }
        resp.sendRedirect(req.getContextPath() + "/perfiles");
    }
}
