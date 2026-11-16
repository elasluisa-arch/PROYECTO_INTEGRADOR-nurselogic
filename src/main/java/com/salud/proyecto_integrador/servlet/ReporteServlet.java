package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.model.Paciente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "ReporteServlet", urlPatterns = {"/reportes"})
public class ReporteServlet extends HttpServlet {

    private final PacienteDAO pacienteDAO           = new PacienteDAO();
    private final EvaluacionClinicaDAO evalDAO      = new EvaluacionClinicaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String tipo = req.getParameter("tipo");
        if (tipo == null) tipo = "pacientes";

        switch (tipo) {
            case "exportar_csv" -> exportarCSVPacientes(req, resp);
            case "evaluaciones"  -> {
                Map<Integer, Paciente> pacienteMap = pacienteDAO.listarTodos()
                        .stream()
                        .collect(Collectors.toMap(Paciente::getIdPaciente, p -> p));
                req.setAttribute("evaluaciones", evalDAO.listarActivas());
                req.setAttribute("pacienteMap", pacienteMap);
                req.setAttribute("tipoReporte", "evaluaciones");
                req.getRequestDispatcher("/WEB-INF/views/reportes/reporte.jsp").forward(req, resp);
            }
            case "evaluacionesPaciente" -> {
                String idStr = req.getParameter("idPaciente");
                if (idStr == null || idStr.isBlank()) {
                    resp.sendRedirect(req.getContextPath() + "/reportes?tipo=pacientes");
                    return;
                }
                Integer idPaciente = Integer.parseInt(idStr);
                Paciente paciente = pacienteDAO.buscarPorId(idPaciente);
                if (paciente == null) {
                    resp.sendRedirect(req.getContextPath() + "/reportes?tipo=pacientes");
                    return;
                }
                req.setAttribute("paciente", paciente);
                req.setAttribute("evaluaciones", evalDAO.listarPorPaciente(idPaciente));
                req.setAttribute("tipoReporte", "evaluacionesPaciente");
                req.getRequestDispatcher("/WEB-INF/views/reportes/reporte.jsp").forward(req, resp);
            }
            default -> {
                List<Paciente> pacientes = pacienteDAO.listarTodos();
                req.setAttribute("pacientes", pacientes);
                req.setAttribute("tipoReporte", "pacientes");
                req.getRequestDispatcher("/WEB-INF/views/reportes/reporte.jsp").forward(req, resp);
            }
        }
    }

    // ── Exportar CSV ─────────────────────────────────────────
    private void exportarCSVPacientes(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        List<Paciente> pacientes = pacienteDAO.listarTodos();

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"reporte_pacientes.csv\"");

        PrintWriter pw = resp.getWriter();
        // BOM para que Excel abra con acentos correctamente
        pw.write('\uFEFF');
        // Encabezado
        pw.println("ID,Cedula,Nombres,Apellidos,Fecha Nacimiento,Sexo,Fecha Registro");

        // Filas
        for (Paciente p : pacientes) {
            pw.println(
                    csv(p.getIdPaciente()) + "," +
                            csv(p.getCedula())     + "," +
                            csv(p.getNombres())    + "," +
                            csv(p.getApellidos())  + "," +
                            csv(p.getFechaNacimiento()) + "," +
                            csv(p.getSexo() != null ? ("M".equals(p.getSexo()) ? "Masculino" : "Femenino") : "") + "," +
                            csv(p.getFechaRegistro())
            );
        }
        pw.flush();
    }

    /** Escapa comillas en un valor CSV */
    private String csv(Object val) {
        if (val == null) return "";
        String s = val.toString().replace("\"", "\"\"");
        return "\"" + s + "\"";
    }
}