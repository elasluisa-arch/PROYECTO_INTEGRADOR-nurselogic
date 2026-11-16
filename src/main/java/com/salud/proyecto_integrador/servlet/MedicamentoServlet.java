package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.MedicamentoDAO;
import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.model.CategoriaMedicamento;
import com.salud.proyecto_integrador.dao.CategoriaMedicamentoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(name = "MedicamentoServlet", urlPatterns = { "/medicamentos" })
public class MedicamentoServlet extends HttpServlet {

    private final MedicamentoDAO dao = new MedicamentoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "listar";

        switch (action) {
            case "nuevo" -> {
                req.setAttribute("categorias", new CategoriaMedicamentoDAO().listarActivas());
                req.getRequestDispatcher("/WEB-INF/views/medicamentos/formulario.jsp").forward(req, resp);
            }
            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Medicamento m = dao.buscarPorId(id);
                if (m == null) {
                    resp.sendRedirect(req.getContextPath() + "/medicamentos");
                    return;
                }
                req.setAttribute("medicamento", m);
                req.setAttribute("categorias", new CategoriaMedicamentoDAO().listarActivas());
                req.getRequestDispatcher("/WEB-INF/views/medicamentos/formulario.jsp").forward(req, resp);
            }
            case "eliminar", "inactivar" -> {
                try {
                    dao.eliminarLogico(Integer.parseInt(req.getParameter("id")));
                    req.getSession().setAttribute("flash", "✅ Medicamento marcado como inactivo.");
                } catch (Exception e) {
                    req.getSession().setAttribute("flashError", "No se pudo inactivar: " + e.getMessage());
                }
                resp.sendRedirect(req.getContextPath() + "/medicamentos");
            }
            case "reactivar" -> {
                try {
                    dao.reactivar(Integer.parseInt(req.getParameter("id")));
                    req.getSession().setAttribute("flash", "✅ Medicamento reactivado correctamente.");
                } catch (Exception e) {
                    req.getSession().setAttribute("flashError", "No se pudo reactivar: " + e.getMessage());
                }
                resp.sendRedirect(req.getContextPath() + "/medicamentos");
            }
            case "autocompletarNombre" -> {
                String parcial = req.getParameter("nombre");
                List<Medicamento> encontrados = (parcial != null && !parcial.isBlank())
                        ? dao.buscarPorNombre(parcial.trim()) : dao.listarTodos();

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < encontrados.size(); i++) {
                    Medicamento m = encontrados.get(i);
                    if (i > 0) json.append(",");
                    json.append("{")
                            .append("\"idMedicamento\":").append(m.getIdMedicamento()).append(",")
                            .append("\"codigo\":\"").append(m.getCodigo() != null ? m.getCodigo().replace("\"", "") : "").append("\",")
                            .append("\"nombre\":\"").append(m.getNombre() != null ? m.getNombre().replace("\"", "") : "").append("\",")
                            .append("\"concentracion\":\"").append(m.getConcentracion() != null ? m.getConcentracion().replace("\"", "") : "").append("\",")
                            .append("\"categoriaNombre\":\"").append(m.getCategoria() != null && m.getCategoria().getNombre() != null ? m.getCategoria().getNombre().replace("\"", "") : "Sin categoría").append("\",")
                            .append("\"estado\":\"").append(m.getEstado() != null ? m.getEstado() : "ACTIVO").append("\"")
                            .append("}");
                }
                json.append("]");

                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().print(json.toString());
            }
            default -> {
                String buscar = req.getParameter("buscar");
                if (buscar != null && !buscar.isBlank()) {
                    req.setAttribute("medicamentos", dao.buscarPorNombre(buscar.trim()));
                    req.setAttribute("buscar", buscar);
                } else {
                    req.setAttribute("medicamentos", dao.listarTodos());
                }
                req.getRequestDispatcher("/WEB-INF/views/medicamentos/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        boolean esEdicion = "actualizar".equals(action);

        Medicamento m = new Medicamento();
        String idStr = req.getParameter("idMedicamento");
        if (idStr != null && !idStr.isBlank())
            m.setIdMedicamento(Integer.parseInt(idStr));

        if (esEdicion) {
            // En edición se conserva el código original, no se regenera
            m.setCodigo(req.getParameter("codigo"));
        }

        m.setNombre(req.getParameter("nombre"));
        m.setConcentracion(req.getParameter("concentracion"));
        m.setPrincipioActivo(req.getParameter("principioActivo"));
        m.setFormaFarmaceutica(req.getParameter("formaFarmaceutica"));
        m.setViaAdministracion(req.getParameter("viaAdministracion"));

        String idCat = req.getParameter("idCategoria");
        Integer idCategoria = null;
        if (idCat != null && !idCat.isBlank()) {
            idCategoria = Integer.parseInt(idCat);
            CategoriaMedicamento cat = new CategoriaMedicamento();
            cat.setIdCategoria(idCategoria);
            m.setCategoria(cat);
        }

        String stockStr = req.getParameter("stock");
        if (stockStr != null && !stockStr.isBlank()) {
            m.setStock(Integer.parseInt(stockStr));
        }

        m.setRequiereDilucion(req.getParameter("requiereDilucion") != null);

        BigDecimal dosisMin = parseDecOpt(req.getParameter("dosisMinMgkg"));
        BigDecimal dosisMax = parseDecOpt(req.getParameter("dosisMaxMgkg"));
        BigDecimal dosisAbs = parseDecOpt(req.getParameter("dosisMaxAbsoluta"));
        m.setDosisMinMgkg(dosisMin);
        m.setDosisMaxMgkg(dosisMax);
        m.setDosisMaxAbsoluta(dosisAbs);

        String errorValidacion = validarCamposObligatorios(m, esEdicion);
        if (errorValidacion == null) {
            errorValidacion = validarRangoDosis(dosisMin, dosisMax, dosisAbs);
        }

        if (errorValidacion != null) {
            mostrarErrorFormulario(req, resp, m, errorValidacion);
            return;
        }

        try {
            if (esEdicion) {
                dao.actualizar(m);
                req.getSession().setAttribute("flash", "Medicamento actualizado.");
            } else {
                // Generar el código automáticamente según el bloque de la categoría
                m.setCodigo(dao.generarSiguienteCodigo(idCategoria));
                dao.guardar(m);
                req.getSession().setAttribute("flash", "Medicamento registrado con código " + m.getCodigo() + ".");
            }
            resp.sendRedirect(req.getContextPath() + "/medicamentos");
        } catch (Exception e) {
            mostrarErrorFormulario(req, resp, m, "Error: " + e.getMessage());
        }
    }

    private String validarCamposObligatorios(Medicamento m, boolean esEdicion) {
        if (esEdicion && isBlank(m.getCodigo())) return "El código es obligatorio.";
        if (isBlank(m.getNombre())) return "El nombre comercial es obligatorio.";
        if (isBlank(m.getPrincipioActivo())) return "El principio activo es obligatorio.";
        if (isBlank(m.getConcentracion())) return "La concentración es obligatoria.";
        if (isBlank(m.getFormaFarmaceutica())) return "La forma farmacéutica es obligatoria.";
        if (isBlank(m.getViaAdministracion())) return "La vía de administración es obligatoria.";
        if (m.getCategoria() == null || m.getCategoria().getIdCategoria() == null) return "Debe seleccionar una categoría.";
        if (m.getStock() == null || m.getStock() < 0) return "El stock inicial debe ser un número mayor o igual a cero.";
        return null;
    }

    private String validarRangoDosis(BigDecimal min, BigDecimal max, BigDecimal absoluta) {
        if (min != null && min.compareTo(BigDecimal.ZERO) < 0) return "La dosis mínima no puede ser negativa.";
        if (max != null && max.compareTo(BigDecimal.ZERO) < 0) return "La dosis máxima no puede ser negativa.";
        if (absoluta != null && absoluta.compareTo(BigDecimal.ZERO) < 0) return "La dosis máxima absoluta no puede ser negativa.";
        if (min != null && max != null && min.compareTo(max) > 0) {
            return "La dosis mínima (mg/kg) no puede ser mayor que la dosis máxima (mg/kg).";
        }
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private void mostrarErrorFormulario(HttpServletRequest req, HttpServletResponse resp, Medicamento m, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("error", mensaje);
        req.setAttribute("medicamento", m);
        req.setAttribute("categorias", new CategoriaMedicamentoDAO().listarActivas());
        req.getRequestDispatcher("/WEB-INF/views/medicamentos/formulario.jsp").forward(req, resp);
    }

    private BigDecimal parseDecOpt(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.replace(",", ".")); } catch (Exception e) { return null; }
    }
}