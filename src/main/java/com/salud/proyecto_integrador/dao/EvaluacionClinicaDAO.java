package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import jakarta.persistence.EntityManager;

import java.util.List;

public class EvaluacionClinicaDAO {

    public void guardar(EvaluacionClinica evaluacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(evaluacion);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public EvaluacionClinica buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(EvaluacionClinica.class, id);
        } finally { em.close(); }
    }

    public List<EvaluacionClinica> listarPorPaciente(Integer idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT e FROM EvaluacionClinica e WHERE e.idPaciente = :id ORDER BY e.fechaRegistro DESC",
                    EvaluacionClinica.class)
                    .setParameter("id", idPaciente)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<EvaluacionClinica> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT e FROM EvaluacionClinica e ORDER BY e.fechaRegistro DESC",
                    EvaluacionClinica.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public EvaluacionClinica ultimaEvaluacionPaciente(Integer idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<EvaluacionClinica> result = em.createQuery(
                    "SELECT e FROM EvaluacionClinica e WHERE e.idPaciente = :id ORDER BY e.fechaRegistro DESC",
                    EvaluacionClinica.class)
                    .setParameter("id", idPaciente)
                    .setMaxResults(1)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    public long contarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e) FROM EvaluacionClinica e", Long.class).getSingleResult();
        } finally { em.close(); }
    }

    // ── BORRADO LÓGICO ─────────────────────────────────────────
    /**
     * Marca la evaluación como ELIMINADO en la BD (no la borra físicamente).
     * Usa SQL nativo porque el modelo puede no tener el campo 'estado'.
     */
    public void eliminarLogico(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.createNativeQuery(
                "UPDATE evaluaciones_clinicas SET estado = 'ELIMINADO' WHERE id_evaluacion = :id")
                .setParameter("id", id)
                .executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── LISTAR SOLO ACTIVAS ────────────────────────────────────
    /**
     * Lista solo las evaluaciones con estado = 'ACTIVO' (no eliminadas).
     * Filtra con SQL nativo para no depender del campo en el modelo JPA.
     */
    @SuppressWarnings("unchecked")
    public List<EvaluacionClinica> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Intenta filtrar por estado; si la columna no existe aún, cae al listarTodas()
            try {
                return em.createNativeQuery(
                    "SELECT * FROM evaluaciones_clinicas " +
                    "WHERE estado IS NULL OR estado = 'ACTIVO' " +
                    "ORDER BY fecha_registro DESC",
                    EvaluacionClinica.class)
                    .getResultList();
            } catch (Exception ex) {
                // Columna aún no existe en BD — devuelve todas
                return listarTodas();
            }
        } finally { em.close(); }
    }
}

