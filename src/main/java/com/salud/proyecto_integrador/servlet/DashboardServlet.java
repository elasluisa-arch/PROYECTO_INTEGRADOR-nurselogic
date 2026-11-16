package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.config.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Dashboard optimizado: ejecuta TODAS las queries con un solo EntityManager
 * en vez de abrir/cerrar 7 conexiones separadas.
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            // ── 4 contadores (queries livianas) ──────────────────
            long totalPacientes = em.createQuery(
                    "SELECT COUNT(p) FROM Paciente p", Long.class)
                    .getSingleResult();

            long totalEvaluaciones = em.createQuery(
                    "SELECT COUNT(e) FROM EvaluacionClinica e", Long.class)
                    .getSingleResult();

            long alertasSeveras = em.createQuery(
                    "SELECT COUNT(a) FROM AlertaClinica a WHERE a.nivel = 'SEVERO' AND a.estado = 'ACTIVO'", Long.class)
                    .getSingleResult();

            long totalCalculos = em.createQuery(
                    "SELECT COUNT(c) FROM CalculoFarmacologico c", Long.class)
                    .getSingleResult();

            // ── Alertas recientes (máx 50) ───────────────────────
            List<?> alertasRecientes = em.createQuery(
                    "SELECT a FROM AlertaClinica a WHERE a.nivel IN ('SEVERO','MODERADO','LEVE') AND a.estado = 'ACTIVO' ORDER BY a.fechaRegistro DESC")
                    .setMaxResults(50)
                    .getResultList();

            // ── Reportes agregados ───────────────────────────────
            List<?> reportePatologias;
            try {
                reportePatologias = em.createQuery(
                        "SELECT pp.patologia.nombre, COUNT(DISTINCT pp.paciente.idPaciente) " +
                        "FROM PacientePatologia pp GROUP BY pp.patologia.nombre " +
                        "ORDER BY COUNT(pp.paciente.idPaciente) DESC")
                        .getResultList();
            } catch (Exception e) {
                reportePatologias = Collections.emptyList();
            }

            List<?> reporteMedicamentos;
            try {
                reporteMedicamentos = em.createNativeQuery(
                        "SELECT m.nombre, COUNT(DISTINCT e.id_paciente) " +
                        "FROM prescripciones p " +
                        "JOIN medicamentos m ON p.id_medicamento = m.id_medicamento " +
                        "JOIN evaluaciones_clinicas e ON p.id_evaluacion = e.id_evaluacion " +
                        "GROUP BY m.nombre " +
                        "ORDER BY COUNT(DISTINCT e.id_paciente) DESC")
                        .getResultList();
            } catch (Exception e) {
                reporteMedicamentos = Collections.emptyList();
            }

            // ── Setear atributos para el JSP ─────────────────────
            req.setAttribute("totalPacientes", totalPacientes);
            req.setAttribute("totalEvaluaciones", totalEvaluaciones);
            req.setAttribute("alertasSeveras", alertasSeveras);
            req.setAttribute("totalCalculos", totalCalculos);
            req.setAttribute("alertasRecientes", alertasRecientes);
            req.setAttribute("reportePatologias", reportePatologias);
            req.setAttribute("reporteMedicamentos", reporteMedicamentos);

        } finally {
            em.close();
        }

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}

