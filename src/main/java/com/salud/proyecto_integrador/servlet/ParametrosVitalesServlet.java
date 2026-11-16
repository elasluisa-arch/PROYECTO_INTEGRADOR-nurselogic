package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.ParametrosVitalesDAO;
import com.salud.proyecto_integrador.model.ParametrosVitales;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "ParametrosVitalesServlet", urlPatterns = {"/parametros"})
public class ParametrosVitalesServlet extends HttpServlet {

    private final ParametrosVitalesDAO dao = new ParametrosVitalesDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {
            case "nuevo" -> req.getRequestDispatcher("/WEB-INF/views/parametros/formulario.jsp").forward(req, resp);
            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                ParametrosVitales p = dao.buscarPorId(id);
                if (p == null) { resp.sendRedirect(req.getContextPath() + "/parametros"); return; }
                req.setAttribute("paramObj", p);
                req.getRequestDispatcher("/WEB-INF/views/parametros/formulario.jsp").forward(req, resp);
            }
            case "inactivar", "eliminar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                dao.eliminarLogico(id);
                req.getSession().setAttribute("flash", "✅ Parámetro de alerta inactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/parametros");
            }
            case "reactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                dao.reactivar(id);
                req.getSession().setAttribute("flash", "✅ Parámetro de alerta reactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/parametros");
            }
            default -> {
                req.setAttribute("parametros", dao.listarTodos());
                req.getRequestDispatcher("/WEB-INF/views/parametros/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String codigo = req.getParameter("codigo") != null ? req.getParameter("codigo").trim() : "";
        String nombre = req.getParameter("nombre") != null ? req.getParameter("nombre").trim() : "";
        String unidad = req.getParameter("unidad") != null ? req.getParameter("unidad").trim() : "";
        String idStr  = req.getParameter("idParametro");
        Integer idActual = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;

        if (codigo.isBlank() || nombre.isBlank()) {
            req.setAttribute("error", "⚠ El código y el nombre del parámetro son obligatorios.");
            if (idActual != null) req.setAttribute("paramObj", dao.buscarPorId(idActual));
            req.getRequestDispatcher("/WEB-INF/views/parametros/formulario.jsp").forward(req, resp);
            return;
        }

        ParametrosVitales p = idActual != null ? dao.buscarPorId(idActual) : new ParametrosVitales();
        if (p == null) p = new ParametrosVitales();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setUnidad(unidad);

        try {
            p.setMinNormal(parseBD(req.getParameter("minNormal")));
            p.setMaxNormal(parseBD(req.getParameter("maxNormal")));
            p.setMinLeve(parseBD(req.getParameter("minLeve")));
            p.setMaxLeve(parseBD(req.getParameter("maxLeve")));
            p.setMinModerado(parseBD(req.getParameter("minModerado")));
            p.setMaxModerado(parseBD(req.getParameter("maxModerado")));
            p.setMinSevero(parseBD(req.getParameter("minSevero")));
            p.setMaxSevero(parseBD(req.getParameter("maxSevero")));
            p.setEstado("ACTIVO");
            p.setActivo((byte) 1);

            if ("actualizar".equals(action)) {
                dao.actualizar(p);
                req.getSession().setAttribute("flash", "✅ Parámetro vital actualizado correctamente.");
            } else {
                dao.guardar(p);
                req.getSession().setAttribute("flash", "✅ Parámetro vital '" + nombre + "' registrado correctamente.");
            }
            resp.sendRedirect(req.getContextPath() + "/parametros");
        } catch (Exception e) {
            req.setAttribute("error", "Error al guardar parámetro: " + e.getMessage());
            if (idActual != null) req.setAttribute("paramObj", p);
            req.getRequestDispatcher("/WEB-INF/views/parametros/formulario.jsp").forward(req, resp);
        }
    }

    private BigDecimal parseBD(String str) {
        if (str == null || str.isBlank()) return null;
        return new BigDecimal(str.trim());
    }
}
