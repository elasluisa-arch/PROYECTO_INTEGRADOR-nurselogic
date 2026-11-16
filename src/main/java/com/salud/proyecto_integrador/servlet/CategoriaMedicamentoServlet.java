package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.CategoriaMedicamentoDAO;
import com.salud.proyecto_integrador.model.CategoriaMedicamento;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "CategoriaMedicamentoServlet", urlPatterns = {"/categorias-medicamento"})
public class CategoriaMedicamentoServlet extends HttpServlet {

    private final CategoriaMedicamentoDAO dao = new CategoriaMedicamentoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        if ("listar".equals(action)) {
            req.setAttribute("categorias", dao.listarActivas());
            req.getRequestDispatcher("/WEB-INF/views/categorias_medicamento/listar.jsp").forward(req, resp);
        } else if ("formulario".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/views/categorias_medicamento/formulario.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String nombre = req.getParameter("nombre");

        if (nombre == null || nombre.trim().isEmpty()) {
            req.getSession().setAttribute("error", "⚠ El nombre de la categoría es obligatorio.");
            resp.sendRedirect(req.getContextPath() + "/categorias-medicamento?action=formulario");
            return;
        }

        try {
            CategoriaMedicamento categoria = new CategoriaMedicamento();
            categoria.setNombre(nombre.trim());
            dao.guardar(categoria);
            req.getSession().setAttribute("flash", "✅ Categoría guardada correctamente.");
            resp.sendRedirect(req.getContextPath() + "/categorias-medicamento");
        } catch (Exception e) {
            req.getSession().setAttribute("error", "Error al guardar: Posiblemente ya existe una categoría con ese nombre.");
            resp.sendRedirect(req.getContextPath() + "/categorias-medicamento?action=formulario");
        }
    }
}
