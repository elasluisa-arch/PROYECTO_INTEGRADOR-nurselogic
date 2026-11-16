package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.PatologiaDAO;
import com.salud.proyecto_integrador.model.Patologia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "PatologiaServlet", urlPatterns = {"/patologias"})
public class PatologiaServlet extends HttpServlet {

    private final PatologiaDAO dao = new PatologiaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {
            case "nuevo" -> req.getRequestDispatcher("/WEB-INF/views/patologias/formulario.jsp").forward(req, resp);
            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Patologia p = dao.buscarPorId(id);
                if (p == null) { resp.sendRedirect(req.getContextPath() + "/patologias"); return; }
                req.setAttribute("patologia", p);
                req.getRequestDispatcher("/WEB-INF/views/patologias/formulario.jsp").forward(req, resp);
            }
            default -> {
                req.setAttribute("patologias", dao.listarTodas());
                req.getRequestDispatcher("/WEB-INF/views/patologias/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String tipo = req.getParameter("tipo");
        String codigoCie = req.getParameter("codigoCie");
        String nombre = req.getParameter("nombre");
        String descripcion = req.getParameter("descripcion");
        String estado = req.getParameter("estado");
        String idStr = req.getParameter("idPatologia");

        Patologia p = new Patologia();
        if (idStr != null && !idStr.isBlank()) {
            p.setIdPatologia(Integer.parseInt(idStr));
        }
        p.setTipo(tipo);
        p.setCodigoCie(codigoCie != null ? codigoCie.trim() : "");
        p.setNombre(nombre != null ? nombre.trim() : "");
        p.setDescripcion(descripcion != null ? descripcion.trim() : "");
        p.setEstado(estado);

        try {
            if ("actualizar".equals(action)) {
                dao.actualizar(p);
                req.getSession().setAttribute("flash", "✅ Patología actualizada correctamente.");
            } else {
                dao.guardar(p);
                req.getSession().setAttribute("flash", "✅ Patología registrada.");
            }
            resp.sendRedirect(req.getContextPath() + "/patologias");
        } catch (Exception e) {
            req.setAttribute("error", "Error: " + e.getMessage());
            req.setAttribute("patologia", p);
            req.getRequestDispatcher("/WEB-INF/views/patologias/formulario.jsp").forward(req, resp);
        }
    }
}
