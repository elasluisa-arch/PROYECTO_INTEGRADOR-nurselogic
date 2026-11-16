package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.AlertaClinicaDAO;
import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.model.AlertaClinica;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.Paciente;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AlertaServlet", urlPatterns = {"/alertas"})
public class AlertaServlet extends HttpServlet {

    private final AlertaClinicaDAO alertaDAO = new AlertaClinicaDAO();
    private final EvaluacionClinicaDAO evalDAO = new EvaluacionClinicaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {
            case "atender" -> {
                Long id = Long.parseLong(req.getParameter("id"));
                alertaDAO.atenderAlerta(id);
                req.getSession().setAttribute("flash", "✅ Alerta marcada como ATENDIDA.");
                resp.sendRedirect(req.getContextPath() + "/alertas");
            }
            case "inactivar", "eliminar" -> {
                Long id = Long.parseLong(req.getParameter("id"));
                alertaDAO.eliminarLogico(id);
                req.getSession().setAttribute("flash", "✅ Alerta inactivada correctamente.");
                resp.sendRedirect(req.getContextPath() + "/alertas");
            }
            default -> {
                List<AlertaClinica> listaAlertas = alertaDAO.listarTodas();
                Map<Integer, EvaluacionClinica> evalMap = new HashMap<>();
                Map<Integer, String> pacMap = new HashMap<>();

                for (AlertaClinica a : listaAlertas) {
                    if (a.getIdEvaluacion() != null && !evalMap.containsKey(a.getIdEvaluacion())) {
                        EvaluacionClinica ev = evalDAO.buscarPorId(a.getIdEvaluacion());
                        if (ev != null) {
                            evalMap.put(ev.getIdEvaluacion(), ev);
                            if (ev.getIdPaciente() != null && !pacMap.containsKey(ev.getIdPaciente())) {
                                Paciente p = pacienteDAO.buscarPorId(ev.getIdPaciente());
                                if (p != null) pacMap.put(p.getIdPaciente(), p.getNombreCompleto());
                            }
                        }
                    }
                }

                req.setAttribute("alertas", listaAlertas);
                req.setAttribute("evaluacionesMap", evalMap);
                req.setAttribute("pacientesMap", pacMap);
                req.getRequestDispatcher("/WEB-INF/views/alertas/lista.jsp").forward(req, resp);
            }
        }
    }
}
