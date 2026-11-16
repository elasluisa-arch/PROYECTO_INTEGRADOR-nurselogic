package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.MedicamentoDAO;
import com.salud.proyecto_integrador.dao.PrescripcionDAO;
import com.salud.proyecto_integrador.dao.CalculoFarmacologicoDAO;
import com.salud.proyecto_integrador.model.Prescripcion;
import com.salud.proyecto_integrador.model.CalculoFarmacologico;
import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.validator.PrescripcionDosisValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestión de Prescripciones médicas.
 * Solo Admin y Médico pueden acceder (el filtro ya lo garantiza).
 * Campos obligatorios: id_evaluacion, id_medicamento, dosis, frecuencia, dias.
 */
@WebServlet(name = "PrescripcionServlet", urlPatterns = {"/prescripciones"})
public class PrescripcionServlet extends HttpServlet {

    private final PrescripcionDAO    dao           = new PrescripcionDAO();
    private final EvaluacionClinicaDAO evaluacionDAO = new EvaluacionClinicaDAO();
    private final MedicamentoDAO     medDAO        = new MedicamentoDAO();
    private final CalculoFarmacologicoDAO calculoDAO = new CalculoFarmacologicoDAO();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {

            case "nuevo" -> {
                String idEvalStr = req.getParameter("idEvaluacion");
                if (idEvalStr != null && !idEvalStr.isBlank()) {
                    req.setAttribute("evaluacion",
                            evaluacionDAO.buscarPorId(Integer.parseInt(idEvalStr)));
                }
                req.setAttribute("medicamentos", medDAO.listarTodos());
                req.getRequestDispatcher("/WEB-INF/views/prescripciones/formulario.jsp")
                        .forward(req, resp);
            }

            case "ver" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("prescripcion", dao.buscarPorId(id));
                req.getRequestDispatcher("/WEB-INF/views/prescripciones/detalle.jsp")
                        .forward(req, resp);
            }

            default -> {
                String idEvalStr = req.getParameter("idEvaluacion");
                if (idEvalStr != null && !idEvalStr.isBlank()) {
                    req.setAttribute("prescripciones",
                            dao.listarPorEvaluacion(Integer.parseInt(idEvalStr)));
                    req.setAttribute("idEvaluacion", idEvalStr);
                } else {
                    req.setAttribute("prescripciones", dao.listarTodas());
                }
                req.getRequestDispatcher("/WEB-INF/views/prescripciones/lista.jsp")
                        .forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idEvalStr = req.getParameter("idEvaluacion");
        String[] idMedArray = req.getParameterValues("idMedicamento");
        String[] dosisArray = req.getParameterValues("dosis");
        String[] viaArray = req.getParameterValues("viaAdministracion");
        String[] freqArray = req.getParameterValues("frecuencia");
        String[] diasArray = req.getParameterValues("dias");
        String[] obsArray = req.getParameterValues("observaciones");

        // ── Phase 1: validate ALL rows ────────────────────────
        StringBuilder errores = new StringBuilder();
        if (idEvalStr == null || idEvalStr.isBlank()) {
            errores.append("Debe seleccionar una evaluación. ");
        }
        if (idMedArray == null || idMedArray.length == 0) {
            errores.append("Debe seleccionar al menos un medicamento. ");
        }
        int rows = (idMedArray != null) ? idMedArray.length : 0;
        for (int i = 0; i < rows; i++) {
            if (idMedArray[i] == null || idMedArray[i].isBlank()) {
                errores.append("Fila "+(i+1)+": debe seleccionar un medicamento. ");
            }
            if (dosisArray == null || dosisArray[i] == null || dosisArray[i].trim().isBlank()) {
                errores.append("Fila "+(i+1)+": la dosis es obligatoria. ");
            } else if (idMedArray[i] != null && !idMedArray[i].isBlank()) {
                Medicamento med = medDAO.buscarPorId(Integer.parseInt(idMedArray[i]));
                String viaFila = (viaArray != null && viaArray[i] != null) ? viaArray[i].trim() : null;
                String errorDosis = PrescripcionDosisValidator.validar(med, dosisArray[i].trim(), viaFila);
                if (errorDosis != null) {
                    errores.append("Fila "+(i+1)+": "+errorDosis+". ");
                }
            }
            if (freqArray == null || freqArray[i] == null || freqArray[i].trim().isBlank()) {
                errores.append("Fila "+(i+1)+": la frecuencia es obligatoria. ");
            }
            if (diasArray == null || diasArray[i] == null || diasArray[i].trim().isBlank()) {
                errores.append("Fila "+(i+1)+": los días de tratamiento son obligatorios. ");
            }
        }

        if (errores.length() > 0) {
            req.setAttribute("error", "⚠ " + errores);
            if (idEvalStr != null && !idEvalStr.isBlank()) {
                req.setAttribute("evaluacion", evaluacionDAO.buscarPorId(Integer.parseInt(idEvalStr)));
            }
            req.setAttribute("medicamentos", medDAO.listarTodos());
            req.getRequestDispatcher("/WEB-INF/views/prescripciones/formulario.jsp").forward(req, resp);
            return;
        }

        // ── Phase 2: persist each prescription ───────────────────
        try {
            // Obtener id del paciente asociado a la evaluación (solo una vez)
            Integer idPaciente = evaluacionDAO.buscarPorId(Integer.parseInt(idEvalStr)).getIdPaciente();
            for (int i = 0; i < rows; i++) {
                Prescripcion p = new Prescripcion();
                p.setIdEvaluacion(Integer.parseInt(idEvalStr));
                p.setIdMedicamento(Integer.parseInt(idMedArray[i]));
                p.setDosis(dosisArray[i].trim());
                p.setViaAdministracion(viaArray != null && viaArray[i] != null && !viaArray[i].isBlank() ? viaArray[i].trim() : null);
                p.setFrecuencia(freqArray[i].trim());
                p.setDuracionDias(Integer.parseInt(diasArray[i].trim()));
                p.setObservaciones(obsArray != null && obsArray[i] != null ? obsArray[i].trim() : null);
                dao.guardar(p);
                if (p.getIdMedicamento() != null) {
                    // Generar cálculo farmacológico asociado
                    CalculoFarmacologico calc = new CalculoFarmacologico();
                    calc.setIdPaciente(idPaciente);
                    calc.setIdEvaluacion(Integer.parseInt(idEvalStr));
                    calc.setIdMedicamento(p.getIdMedicamento());
                    try {
                        calc.setDosisPrescrita(new BigDecimal(p.getDosis().replaceAll("[^0-9.]", "")));
                    } catch (Exception ignore) {}
                    calc.setVolumenMl(calc.getDosisPrescrita());
                    calc.setHorasTotales(BigDecimal.valueOf(p.getDuracionDias() != null ? p.getDuracionDias() * 24L : 0));
                    calc.setTipoGoteo("MACRO");
                    calc.setFactorGoteo((byte)20);
                    calc.calcular();
                    calculoDAO.guardar(calc);
                }
            }
            req.getSession().setAttribute("flash", "✅ Prescripciones registradas correctamente.");
            resp.sendRedirect(req.getContextPath() + "/prescripciones?idEvaluacion=" + idEvalStr);
        } catch (Exception e) {
            req.setAttribute("error", "Error al guardar: " + e.getMessage());
            if (idEvalStr != null && !idEvalStr.isBlank()) {
                req.setAttribute("evaluacion", evaluacionDAO.buscarPorId(Integer.parseInt(idEvalStr)));
            }
            req.setAttribute("medicamentos", medDAO.listarTodos());
            req.getRequestDispatcher("/WEB-INF/views/prescripciones/formulario.jsp").forward(req, resp);
        }
    }

}