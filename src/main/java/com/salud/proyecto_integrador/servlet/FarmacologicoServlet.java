package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.CalculoFarmacologicoDAO;
import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.MedicamentoDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.model.CalculoFarmacologico;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.model.Paciente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "FarmacologicoServlet", urlPatterns = {"/farmacologico"})
public class FarmacologicoServlet extends HttpServlet {

    private final CalculoFarmacologicoDAO calculoDAO = new CalculoFarmacologicoDAO();
    private final PacienteDAO pacienteDAO             = new PacienteDAO();
    private final MedicamentoDAO medicamentoDAO        = new MedicamentoDAO();
    private final EvaluacionClinicaDAO evaluacionDAO  = new EvaluacionClinicaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "formulario";

        switch (action) {
            case "ver" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                CalculoFarmacologico c = calculoDAO.buscarPorId(id);
                if (c == null) { resp.sendRedirect(req.getContextPath() + "/farmacologico?action=historial"); return; }
                req.setAttribute("calculo", c);
                req.setAttribute("paciente", pacienteDAO.buscarPorId(c.getIdPaciente()));
                if (c.getIdMedicamento() != null) {
                    req.setAttribute("medicamento", medicamentoDAO.buscarPorId(c.getIdMedicamento()));
                }
                req.getRequestDispatcher("/WEB-INF/views/farmacologico/resultado.jsp").forward(req, resp);
            }
            case "historial" -> {
                Map<Integer, Paciente> pacienteMap = pacienteDAO.listarTodos()
                        .stream()
                        .collect(Collectors.toMap(Paciente::getIdPaciente, p -> p));
                req.setAttribute("calculos", calculoDAO.listarTodos());
                req.setAttribute("pacienteMap", pacienteMap);
                req.getRequestDispatcher("/WEB-INF/views/farmacologico/lista.jsp").forward(req, resp);
            }
            case "tieneEvaluacion" -> {
                Integer idPaciente = Integer.parseInt(req.getParameter("idPaciente"));
                EvaluacionClinica ultima = evaluacionDAO.ultimaEvaluacionPaciente(idPaciente);

                String pesoJson = (ultima != null && ultima.getPeso() != null)
                        ? ultima.getPeso().toPlainString()
                        : "null";

                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().print("{\"tieneEvaluacion\":" + (ultima != null)
                        + ",\"peso\":" + pesoJson + "}");
            }
            default -> {
                req.setAttribute("pacientes", pacienteDAO.listarTodos());
                req.setAttribute("medicamentos", medicamentoDAO.listarTodos());
                req.setAttribute("categorias", new com.salud.proyecto_integrador.dao.CategoriaMedicamentoDAO().listarTodas());
                String idPac = req.getParameter("idPaciente");
                if (idPac != null && !idPac.isBlank()) {
                    int idPaciente = Integer.parseInt(idPac);
                    req.setAttribute("idPacienteSeleccionado", idPaciente);
                    Paciente pacSel = pacienteDAO.buscarPorId(idPaciente);
                    req.setAttribute("pacienteSeleccionado", pacSel);

                    EvaluacionClinica ultimaEval = evaluacionDAO.ultimaEvaluacionPaciente(idPaciente);
                    if (ultimaEval == null) {
                        req.setAttribute("sinEvaluacion", true);
                    }
                }
                req.getRequestDispatcher("/WEB-INF/views/farmacologico/formulario.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        CalculoFarmacologico c = new CalculoFarmacologico();
        c.setIdPaciente(parseIntOpt(req.getParameter("idPaciente")));
        c.setIdMedicamento(parseIntOpt(req.getParameter("idMedicamento")));
        c.setDosisPrescrita(parseDec(req.getParameter("dosisPrescrita")));
        c.setDosisUnidad(req.getParameter("dosisUnidad"));
        c.setViaAdministracion(req.getParameter("viaParenteral"));

        if (c.getIdPaciente() == null || c.getIdMedicamento() == null
                || c.getDosisPrescrita() == null || c.getDosisPrescrita().compareTo(BigDecimal.ZERO) <= 0
                || c.getViaAdministracion() == null || c.getViaAdministracion().isBlank()) {
            mostrarErrorFormulario(req, resp,
                    "Seleccione un paciente, medicamento y vía; la dosis debe ser mayor que cero.");
            return;
        }

        Medicamento medicamento = medicamentoDAO.buscarPorId(c.getIdMedicamento());
        if (medicamento == null || medicamento.getCategoria() == null
                || medicamento.getViaAdministracion() == null
                || !contieneVia(medicamento.getViaAdministracion(), c.getViaAdministracion())) {
            mostrarErrorFormulario(req, resp, "La vía seleccionada no corresponde al medicamento.");
            return;
        }

        EvaluacionClinica evaluacion = evaluacionDAO.ultimaEvaluacionPaciente(c.getIdPaciente());
        if (evaluacion == null) {
            mostrarErrorFormulario(req, resp,
                    "El paciente debe tener una evaluación clínica antes de registrar un cálculo farmacológico.");
            return;
        }
        c.setIdEvaluacion(evaluacion.getIdEvaluacion());

        String errorRango = validarRangoDosis(medicamento, evaluacion, c.getDosisPrescrita());
        if (errorRango != null) {
            mostrarErrorFormulario(req, resp, errorRango);
            return;
        }

        // El cálculo de goteo IV aplica según la VÍA seleccionada, no según requiereDilucion
        String volumenStr = req.getParameter("volumenMl");
        String horasStr = req.getParameter("horasTotales");
        boolean esViaIV = "IV".equalsIgnoreCase(c.getViaAdministracion());

        if (esViaIV && (volumenStr == null || volumenStr.isBlank()
                || horasStr == null || horasStr.isBlank())) {
            mostrarErrorFormulario(req, resp,
                    "La vía IV requiere calcular el goteo: ingrese el volumen total y las horas de administración.");
            return;
        }

        if (volumenStr != null && !volumenStr.isBlank() && horasStr != null && !horasStr.isBlank()) {
            c.setVolumenMl(parseDec(volumenStr));
            c.setHorasTotales(parseDec(horasStr));
            if (c.getVolumenMl() == null || c.getVolumenMl().compareTo(BigDecimal.ZERO) <= 0
                    || c.getHorasTotales() == null || c.getHorasTotales().compareTo(BigDecimal.ZERO) <= 0) {
                mostrarErrorFormulario(req, resp,
                        "El volumen y el tiempo de administración deben ser mayores que cero.");
                return;
            }

            String tipoGoteo = req.getParameter("tipoGoteo");
            c.setTipoGoteo(tipoGoteo);
            c.setFactorGoteo("MICRO".equals(tipoGoteo) ? (byte) 60 : (byte) 20);

            c.calcular(); // Calcula gotas/min y microgotas/min
        }

        try {
            calculoDAO.guardar(c);
            req.getSession().setAttribute("flash", "Cálculo realizado y guardado correctamente.");
            resp.sendRedirect(req.getContextPath() + "/farmacologico?action=ver&id=" + c.getIdCalculo());
        } catch (Exception e) {
            mostrarErrorFormulario(req, resp, "Error al calcular: " + e.getMessage());
        }
    }

    private String validarRangoDosis(Medicamento medicamento, EvaluacionClinica evaluacion, BigDecimal dosisPrescrita) {
        BigDecimal peso = evaluacion.getPeso();
        BigDecimal minMgkg = medicamento.getDosisMinMgkg();
        BigDecimal maxMgkg = medicamento.getDosisMaxMgkg();
        BigDecimal maxAbsoluta = medicamento.getDosisMaxAbsoluta();

        BigDecimal limiteSuperior = maxAbsoluta;
        BigDecimal limiteInferior = null;

        if (peso != null && peso.compareTo(BigDecimal.ZERO) > 0) {
            if (maxMgkg != null) {
                BigDecimal maxPorPeso = peso.multiply(maxMgkg);
                if (limiteSuperior == null || maxPorPeso.compareTo(limiteSuperior) < 0) {
                    limiteSuperior = maxPorPeso;
                }
            }
            if (minMgkg != null) {
                limiteInferior = peso.multiply(minMgkg);
            }
        }

        if (limiteSuperior != null && dosisPrescrita.compareTo(limiteSuperior) > 0) {
            return "Dosis fuera de rango: el máximo permitido para este paciente es "
                    + limiteSuperior.stripTrailingZeros().toPlainString() + ".";
        }
        if (limiteInferior != null && dosisPrescrita.compareTo(limiteInferior) < 0) {
            return "Dosis por debajo del rango terapéutico mínimo para este paciente ("
                    + limiteInferior.stripTrailingZeros().toPlainString() + ").";
        }
        return null;
    }

    private boolean contieneVia(String viasMedicamento, String viaSeleccionada) {
        for (String via : viasMedicamento.split(",")) {
            if (via.trim().equalsIgnoreCase(viaSeleccionada)) {
                return true;
            }
        }
        return false;
    }

    private void mostrarErrorFormulario(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("error", mensaje);
        req.setAttribute("pacientes", pacienteDAO.listarTodos());
        req.setAttribute("medicamentos", medicamentoDAO.listarTodos());
        req.setAttribute("categorias",
                new com.salud.proyecto_integrador.dao.CategoriaMedicamentoDAO().listarTodas());
        req.getRequestDispatcher("/WEB-INF/views/farmacologico/formulario.jsp").forward(req, resp);
    }

    private BigDecimal parseDec(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.replace(",",".")); } catch (Exception e) { return null; }
    }
    private Integer parseIntOpt(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }
}