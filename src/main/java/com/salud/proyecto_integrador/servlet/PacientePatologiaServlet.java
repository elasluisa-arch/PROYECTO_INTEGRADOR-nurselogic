package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.dao.PacientePatologiaDAO;
import com.salud.proyecto_integrador.dao.PatologiaDAO;
import com.salud.proyecto_integrador.model.Paciente;
import com.salud.proyecto_integrador.model.PacientePatologia;
import com.salud.proyecto_integrador.model.Patologia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet(name = "PacientePatologiaServlet", urlPatterns = {"/pacientes-patologias"})
public class PacientePatologiaServlet extends HttpServlet {

    private final PacientePatologiaDAO dao = new PacientePatologiaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final PatologiaDAO patologiaDAO = new PatologiaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idPacienteStr = req.getParameter("idPaciente");

        if (idPacienteStr != null && !idPacienteStr.isBlank()) {
            Paciente paciente = pacienteDAO.buscarPorId(Integer.parseInt(idPacienteStr));
            req.setAttribute("paciente", paciente);
        } else {
            req.setAttribute("pacientes", pacienteDAO.listarTodos());
        }

        req.setAttribute("patologias", patologiaDAO.listarTodas());
        req.getRequestDispatcher("/WEB-INF/views/pacientes/asignar_patologia.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idPacienteStr = req.getParameter("idPaciente");
        String idPatologiaStr = req.getParameter("idPatologia");
        String fechaStr = req.getParameter("fechaDiagnostico");
        String observaciones = req.getParameter("observaciones");

        try {
            Paciente paciente = pacienteDAO.buscarPorId(Integer.parseInt(idPacienteStr));
            Patologia patologia = patologiaDAO.buscarPorId(Integer.parseInt(idPatologiaStr));

            PacientePatologia relacion = new PacientePatologia();
            relacion.setPaciente(paciente);
            relacion.setPatologia(patologia);
            if (fechaStr != null && !fechaStr.isBlank()) {
                relacion.setFechaDiagnostico(LocalDate.parse(fechaStr));
            }
            relacion.setObservaciones(observaciones != null ? observaciones.trim() : "");

            dao.guardar(relacion);

            req.getSession().setAttribute("flash", "✅ Patología asignada correctamente.");
            resp.sendRedirect(req.getContextPath() + "/pacientes?action=historial&id=" + idPacienteStr);
        } catch (Exception e) {
            req.setAttribute("error", "Error: " + e.getMessage());
            req.setAttribute("pacientes", pacienteDAO.listarTodos());
            req.setAttribute("patologias", patologiaDAO.listarTodas());
            req.getRequestDispatcher("/WEB-INF/views/pacientes/asignar_patologia.jsp").forward(req, resp);
        }
    }
}