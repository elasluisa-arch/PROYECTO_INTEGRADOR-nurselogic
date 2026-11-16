package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.AlertaClinicaDAO;
import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.model.AlertaClinica;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.service.AlertaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "EvaluacionServlet", urlPatterns = {"/evaluaciones"})
public class EvaluacionServlet extends HttpServlet {

    private final EvaluacionClinicaDAO evalDAO    = new EvaluacionClinicaDAO();
    private final PacienteDAO          pacienteDAO = new PacienteDAO();
    private final AlertaClinicaDAO     alertaDAO   = new AlertaClinicaDAO();
    private final AlertaService        alertaService = new AlertaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {

            case "nueva" -> {
                String idPacStr = req.getParameter("idPaciente");
                if (idPacStr != null && !idPacStr.isBlank()) {
                    // Viene con paciente preseleccionado: cargar datos para mostrar solo-lectura
                    int idPac = Integer.parseInt(idPacStr);
                    req.setAttribute("idPacienteSeleccionado", idPac);
                    req.setAttribute("pacienteSeleccionado", pacienteDAO.buscarPorId(idPac));
                }
                // Siempre cargar lista (se usa si NO hay paciente preseleccionado)
                req.setAttribute("pacientes", pacienteDAO.listarActivos());
                req.getRequestDispatcher("/WEB-INF/views/evaluaciones/formulario.jsp").forward(req, resp);
            }

            case "ver" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                EvaluacionClinica ev = evalDAO.buscarPorId(id);
                if (ev == null) { resp.sendRedirect(req.getContextPath() + "/evaluaciones"); return; }
                req.setAttribute("evaluacion",  ev);
                req.setAttribute("paciente",    pacienteDAO.buscarPorId(ev.getIdPaciente()));
                req.setAttribute("alertas",     alertaDAO.listarPorEvaluacion(id));
                // Importar PrescripcionDAO para mostrar medicamentos
                com.salud.proyecto_integrador.dao.PrescripcionDAO prescDAO = new com.salud.proyecto_integrador.dao.PrescripcionDAO();
                req.setAttribute("prescripciones", prescDAO.listarPorEvaluacion(id));
                req.getRequestDispatcher("/WEB-INF/views/evaluaciones/resultado.jsp").forward(req, resp);
            }

            // ── BORRADO LÓGICO ─────────────────────────────────────
            case "eliminar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                evalDAO.eliminarLogico(id);
                req.getSession().setAttribute("flash", "✅ Evaluación eliminada correctamente.");
                resp.sendRedirect(req.getContextPath() + "/evaluaciones");
            }

            default -> {
                String idPacStr = req.getParameter("idPaciente");
                if (idPacStr != null && !idPacStr.isBlank()) {
                    // ← viene del historial de UN paciente: filtrar solo sus evaluaciones
                    Integer idPac = Integer.parseInt(idPacStr);
                    req.setAttribute("evaluaciones", evalDAO.listarPorPaciente(idPac));
                    req.setAttribute("pacienteFiltro", pacienteDAO.buscarPorId(idPac));
                    req.setAttribute("idPacienteFiltro", idPac);
                } else {
                    // ← lista global: todas las evaluaciones activas
                    req.setAttribute("evaluaciones", evalDAO.listarActivas());
                    // Cargar mapa de pacientes para mostrar nombres
                    Map<Integer, com.salud.proyecto_integrador.model.Paciente> pacienteMap = pacienteDAO.listarTodos()
                            .stream()
                            .collect(Collectors.toMap(com.salud.proyecto_integrador.model.Paciente::getIdPaciente, p -> p));
                    req.setAttribute("pacienteMap", pacienteMap);
                }
                req.getRequestDispatcher("/WEB-INF/views/evaluaciones/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // ── Leer parámetros ────────────────────────────────────────
        String idPacStr       = req.getParameter("idPaciente");
        String fechaEvaluacionStr = req.getParameter("fechaEvaluacion");
        String motivoConsulta = req.getParameter("motivoConsulta");
        String diagnostico    = req.getParameter("diagnostico");
        String observaciones  = req.getParameter("observaciones");
        String temperatura    = req.getParameter("temperatura");
        String presionS    = req.getParameter("presionSistolica");
        String presionD    = req.getParameter("presionDiastolica");
        String frecCard    = req.getParameter("frecuenciaCardiaca");
        String frecResp    = req.getParameter("frecuenciaRespiratoria");
        String spo2        = req.getParameter("saturacionOxigeno");
        String glicemia    = req.getParameter("glicemia");
        String peso        = req.getParameter("peso");
        String estatura    = req.getParameter("estatura");
        String ocular      = req.getParameter("ocular");
        String verbal      = req.getParameter("verbal");
        String motora      = req.getParameter("motora");

        // ── VALIDACIÓN: todos los campos son obligatorios ──────────
        StringBuilder errores = new StringBuilder();

        if (isBlank(idPacStr))    errores.append("⚠ Debe seleccionar un paciente.<br>");
        if (isBlank(fechaEvaluacionStr)) errores.append("⚠ La fecha de evaluación es obligatoria.<br>");
        if (isBlank(temperatura)) errores.append("⚠ La temperatura es obligatoria.<br>");
        if (isBlank(presionS))    errores.append("⚠ La presión sistólica es obligatoria.<br>");
        if (isBlank(presionD))    errores.append("⚠ La presión diastólica es obligatoria.<br>");
        if (isBlank(frecCard))    errores.append("⚠ La frecuencia cardíaca es obligatoria.<br>");
        if (isBlank(frecResp))    errores.append("⚠ La frecuencia respiratoria es obligatoria.<br>");
        if (isBlank(spo2))        errores.append("⚠ La saturación de oxígeno (SpO₂) es obligatoria.<br>");
        if (isBlank(glicemia))    errores.append("⚠ La glicemia es obligatoria.<br>");
        if (isBlank(peso))        errores.append("⚠ El peso es obligatorio.<br>");
        if (isBlank(estatura))    errores.append("⚠ La estatura es obligatoria.<br>");
        if (isBlank(ocular))      errores.append("⚠ Apertura ocular (Glasgow) es obligatoria.<br>");
        if (isBlank(verbal))      errores.append("⚠ Respuesta verbal (Glasgow) es obligatoria.<br>");
        if (isBlank(motora))      errores.append("⚠ Respuesta motora (Glasgow) es obligatoria.<br>");

        if (errores.length() > 0) {
            req.setAttribute("error", errores.toString());
            req.setAttribute("pacientes", pacienteDAO.listarActivos());
            req.getRequestDispatcher("/WEB-INF/views/evaluaciones/formulario.jsp").forward(req, resp);
            return;
        }

        // ── Construir entidad ──────────────────────────────────────
        EvaluacionClinica ev = new EvaluacionClinica();
        ev.setIdPaciente(Integer.parseInt(idPacStr));
        ev.setMotivoConsulta(motivoConsulta);
        ev.setDiagnostico(diagnostico);
        ev.setObservaciones(observaciones);
        ev.setTemperatura(new BigDecimal(temperatura.replace(",", ".")));
        ev.setPresionSistolica(Short.parseShort(presionS));
        ev.setPresionDiastolica(Short.parseShort(presionD));
        ev.setFrecuenciaCardiaca(Short.parseShort(frecCard));
        ev.setFrecuenciaRespiratoria(Short.parseShort(frecResp));
        ev.setSaturacionOxigeno(new BigDecimal(spo2.replace(",", ".")));
        ev.setGlicemia(new BigDecimal(glicemia.replace(",", ".")));
        ev.setPeso(new BigDecimal(peso.replace(",", ".")));
        BigDecimal estaturaCm = new BigDecimal(estatura.replace(",", "."));
        BigDecimal estaturaM = estaturaCm.divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        ev.setEstatura(estaturaM);
        ev.setOcular(Byte.parseByte(ocular));
        ev.setVerbal(Byte.parseByte(verbal));
        ev.setMotora(Byte.parseByte(motora));
        
        // ── Establecer fecha de evaluación ──────────────────────
        try {
            java.time.LocalDate fechaEvaluacion = java.time.LocalDate.parse(fechaEvaluacionStr);
            ev.setFechaRegistro(java.time.LocalDateTime.of(fechaEvaluacion, java.time.LocalTime.now()));
        } catch (Exception e) {
            ev.setFechaRegistro(java.time.LocalDateTime.now());
        }

        ev.calcularImc();
        ev.calcularGlasgow();

        try {
            evalDAO.guardar(ev);
            List<AlertaClinica> alertas = alertaService.generarAlertas(ev);
            req.getSession().setAttribute("flash",
                "✅ Evaluación registrada. Se generaron " + alertas.size() + " alerta(s).");
            resp.sendRedirect(req.getContextPath() + "/evaluaciones?action=ver&id=" + ev.getIdEvaluacion());
        } catch (Exception e) {
            req.setAttribute("error", "Error al guardar: " + e.getMessage());
            req.setAttribute("pacientes", pacienteDAO.listarActivos());
            req.getRequestDispatcher("/WEB-INF/views/evaluaciones/formulario.jsp").forward(req, resp);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
