package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PrescripcionDAO;
import com.salud.proyecto_integrador.dao.CalculoFarmacologicoDAO;
import com.salud.proyecto_integrador.dao.MedicamentoDAO;
import com.salud.proyecto_integrador.model.Paciente;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.Prescripcion;
import com.salud.proyecto_integrador.model.CalculoFarmacologico;
import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.validator.ValidadorCedulaEcuador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;

@WebServlet(name = "PacienteServlet", urlPatterns = {"/pacientes"})
public class PacienteServlet extends HttpServlet {

    private final PacienteDAO dao = new PacienteDAO();
    private final EvaluacionClinicaDAO evalDAO = new EvaluacionClinicaDAO();
    private final PrescripcionDAO prescDAO = new PrescripcionDAO();
    private final CalculoFarmacologicoDAO calcDAO = new CalculoFarmacologicoDAO();
    private final MedicamentoDAO medDAO = new MedicamentoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {

            case "nuevo" -> {
                req.getRequestDispatcher("/WEB-INF/views/pacientes/formulario.jsp").forward(req, resp);
            }

            case "editar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Paciente p = dao.buscarPorId(id);
                if (p == null) { resp.sendRedirect(req.getContextPath() + "/pacientes"); return; }
                req.setAttribute("paciente", p);
                req.getRequestDispatcher("/WEB-INF/views/pacientes/formulario.jsp").forward(req, resp);
            }

            case "inactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                dao.eliminarLogico(id);
                req.getSession().setAttribute("flash", "✅ Paciente inactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/pacientes");
            }

            case "historial" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Paciente pac = dao.buscarPorId(id);
                if (pac == null) { resp.sendRedirect(req.getContextPath() + "/pacientes"); return; }

                List<EvaluacionClinica> evaluaciones = evalDAO.listarPorPaciente(id);
                List<CalculoFarmacologico> todosCalc = calcDAO.listarPorPaciente(id);

                Map<Integer, List<Prescripcion>> prescPorEval = new LinkedHashMap<>();
                Map<Integer, List<CalculoFarmacologico>> calcPorEval = new LinkedHashMap<>();
                Map<Integer, String> nombresMed = new HashMap<>();

                for (EvaluacionClinica ev : evaluaciones) {
                    int idEval = ev.getIdEvaluacion();
                    List<Prescripcion> prescs = prescDAO.listarPorEvaluacion(idEval);
                    prescPorEval.put(idEval, prescs);

                    for (Prescripcion p : prescs) {
                        if (p.getIdMedicamento() != null && !nombresMed.containsKey(p.getIdMedicamento())) {
                            Medicamento m = medDAO.buscarPorId(p.getIdMedicamento());
                            nombresMed.put(p.getIdMedicamento(), m != null ? m.getNombre() + " " + (m.getConcentracion() != null ? m.getConcentracion() : "") : "Medicamento #" + p.getIdMedicamento());
                        }
                    }
                }

                for (CalculoFarmacologico c : todosCalc) {
                    calcPorEval.computeIfAbsent(c.getIdEvaluacion(), k -> new ArrayList<>()).add(c);
                    if (c.getIdMedicamento() != null && !nombresMed.containsKey(c.getIdMedicamento())) {
                        Medicamento m = medDAO.buscarPorId(c.getIdMedicamento());
                        nombresMed.put(c.getIdMedicamento(), m != null ? m.getNombre() + " " + (m.getConcentracion() != null ? m.getConcentracion() : "") : "Medicamento #" + c.getIdMedicamento());
                    }
                }

                req.setAttribute("paciente", pac);
                req.setAttribute("evaluaciones", evaluaciones);
                req.setAttribute("prescPorEval", prescPorEval);
                req.setAttribute("calcPorEval", calcPorEval);
                req.setAttribute("nombresMed", nombresMed);
                req.getRequestDispatcher("/WEB-INF/views/pacientes/historial.jsp").forward(req, resp);
            }

            case "reactivar" -> {
                Integer id = Integer.parseInt(req.getParameter("id"));
                dao.reactivar(id);
                req.getSession().setAttribute("flash", "✅ Paciente reactivado correctamente.");
                resp.sendRedirect(req.getContextPath() + "/pacientes");
            }

            case "verificarCedula" -> {
                String cedula = req.getParameter("cedula");
                String idStr = req.getParameter("idPaciente");
                Integer excludeId = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;

                boolean existe = cedula != null && !cedula.isBlank() && dao.existeCedula(cedula.trim(), excludeId);

                resp.setContentType("application/json;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.print("{\"existe\":" + existe + "}");
                out.flush();
            }

            case "verificarEmail" -> {
                String email = req.getParameter("email");
                String idStr = req.getParameter("idPaciente");
                Integer excludeId = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;

                boolean existe = email != null && !email.isBlank() && dao.existeEmail(email.trim(), excludeId);

                resp.setContentType("application/json;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.print("{\"existe\":" + existe + "}");
                out.flush();
            }

            case "verificarTelefono" -> {
                String telefono = req.getParameter("telefono");
                String idStr = req.getParameter("idPaciente");
                Integer excludeId = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;

                boolean existe = telefono != null && !telefono.isBlank() && dao.existeTelefono(telefono.trim(), excludeId);

                resp.setContentType("application/json;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.print("{\"existe\":" + existe + "}");
                out.flush();
            }
            case "autocompletarCedula" -> {
                String parcial = req.getParameter("cedula");
                List<Paciente> encontrados = (parcial != null && !parcial.isBlank())
                        ? dao.buscarPorCedulaParcial(parcial.trim()) : dao.listarTodos();

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < encontrados.size(); i++) {
                    Paciente p = encontrados.get(i);
                    if (i > 0) json.append(",");
                    json.append("{")
                            .append("\"idPaciente\":").append(p.getIdPaciente()).append(",")
                            .append("\"cedula\":\"").append(p.getCedula()).append("\",")
                            .append("\"nombreCompleto\":\"").append(p.getNombreCompleto().replace("\"", "")).append("\",")
                            .append("\"fechaNacimiento\":\"").append(p.getFechaNacimiento() != null ? p.getFechaNacimiento() : "").append("\",")
                            .append("\"sexo\":\"").append(p.getSexo() != null ? p.getSexo() : "").append("\",")
                            .append("\"fechaRegistro\":\"").append(p.getFechaRegistro() != null ? p.getFechaRegistro().toLocalDate() : "").append("\"")
                            .append("}");
                }
                json.append("]");

                resp.setContentType("application/json;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.print(json.toString());
                out.flush();
            }
            default -> {
                String buscar = req.getParameter("buscar");
                if (buscar != null && !buscar.isBlank()) {
                    req.setAttribute("pacientes", dao.buscarPorNombre(buscar.trim()));
                    req.setAttribute("buscar", buscar);
                } else {
                    req.setAttribute("pacientes", dao.listarTodos());
                }
                req.getRequestDispatcher("/WEB-INF/views/pacientes/lista.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        String cedula      = trim(req.getParameter("cedula"));
        String nombres     = trim(req.getParameter("nombres"));
        String apellidos   = trim(req.getParameter("apellidos"));
        String sexo        = trim(req.getParameter("sexo"));
        String telefono    = trim(req.getParameter("telefono"));
        String direccion   = trim(req.getParameter("direccion"));
        String email       = trim(req.getParameter("email"));
        String fechaNacStr = trim(req.getParameter("fechaNacimiento"));
        String idStr       = req.getParameter("idPaciente");
        Integer idActual   = (idStr != null && !idStr.isBlank()) ? Integer.parseInt(idStr) : null;
        boolean esEditar   = "actualizar".equals(action);

        // ══ Reconstruir lo que la persona ya escribió, para no perderlo ══
        Paciente pacienteConDatos = new Paciente();
        if (idActual != null) pacienteConDatos.setIdPaciente(idActual);
        pacienteConDatos.setCedula(cedula);
        pacienteConDatos.setNombres(nombres);
        pacienteConDatos.setApellidos(apellidos);
        pacienteConDatos.setSexo(sexo);
        pacienteConDatos.setTelefono(telefono);
        pacienteConDatos.setDireccion(direccion);
        pacienteConDatos.setEmail(email);

        // ══ VALIDACIÓN COMPLETA (todos los campos obligatorios) ══════
        StringBuilder errores = new StringBuilder();

        if (cedula.isBlank())      errores.append("⚠ La cédula es obligatoria.<br>");
        if (nombres.isBlank())     errores.append("⚠ Los nombres son obligatorios.<br>");
        if (apellidos.isBlank())   errores.append("⚠ Los apellidos son obligatorios.<br>");
        if (sexo.isBlank())        errores.append("⚠ El sexo es obligatorio.<br>");
        if (telefono.isBlank())    errores.append("⚠ El teléfono es obligatorio.<br>");
        if (direccion.isBlank())   errores.append("⚠ La dirección es obligatoria.<br>");
        if (email.isBlank())       errores.append("⚠ El correo electrónico es obligatorio.<br>");
        if (fechaNacStr.isBlank()) errores.append("⚠ La fecha de nacimiento es obligatoria.<br>");
        if (!cedula.isBlank() && !ValidadorCedulaEcuador.validar(cedula)) {
            errores.append("⚠ La cédula ingresada no es válida.<br>");
        }

        // Cédula única
        if (!cedula.isBlank() && dao.existeCedula(cedula, idActual)) {
            errores.append("⚠ La cédula '").append(cedula).append("' ya está registrada.<br>");
        }

        // Email único
        if (!email.isBlank() && dao.existeEmail(email, idActual)) {
            errores.append("⚠ El correo '").append(email).append("' ya está registrado.<br>");
        }

        // Teléfono único
        if (!telefono.isBlank() && dao.existeTelefono(telefono, idActual)) {
            errores.append("⚠ El teléfono '").append(telefono).append("' ya está registrado.<br>");
        }

        LocalDate fechaNac = null;

        if (!fechaNacStr.isBlank()) {
            try {
                fechaNac = LocalDate.parse(fechaNacStr);
                if (fechaNac.isAfter(LocalDate.now())) {
                    errores.append("⚠ La fecha de nacimiento no puede ser una fecha futura.<br>");
                    fechaNac = null;
                }
            } catch (Exception ex) {
                errores.append("⚠ Formato de fecha de nacimiento inválido.<br>");
            }
        }
        pacienteConDatos.setFechaNacimiento(fechaNac);

        if (errores.length() > 0) {
            req.setAttribute("error", errores.toString());
            req.setAttribute("paciente", pacienteConDatos);
            req.getRequestDispatcher("/WEB-INF/views/pacientes/formulario.jsp").forward(req, resp);
            return;
        }

        // ══ CONSTRUIR ENTIDAD FINAL ═══════════════════════════════════
        Paciente p = pacienteConDatos;

        try {
            if (esEditar) {
                Paciente existente = dao.buscarPorId(idActual);
                if (existente != null) {
                    p.setEstado(existente.getEstado());
                    p.setFechaRegistro(existente.getFechaRegistro());
                }
                dao.actualizar(p);
                req.getSession().setAttribute("flash", "✅ Paciente actualizado correctamente.");
            } else {
                p.setEstado("ACTIVO");
                dao.guardar(p);
                req.getSession().setAttribute("flash",
                        "✅ Paciente registrado: " + p.getNombres() + " " + p.getApellidos());
            }
            resp.sendRedirect(req.getContextPath() + "/pacientes");

        } catch (Exception e) {
            req.setAttribute("error", "Error al guardar: " + e.getMessage());
            req.setAttribute("paciente", p);
            req.getRequestDispatcher("/WEB-INF/views/pacientes/formulario.jsp").forward(req, resp);
        }
    }

    private String trim(String s) {
        return s != null ? s.trim() : "";
    }
}