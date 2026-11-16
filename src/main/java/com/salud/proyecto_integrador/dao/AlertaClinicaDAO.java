package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.AlertaClinica;
import jakarta.persistence.EntityManager;

import java.util.List;

public class AlertaClinicaDAO {

    public void guardar(AlertaClinica alerta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(alerta);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void guardarTodas(List<AlertaClinica> alertas) {
        if (alertas == null || alertas.isEmpty())
            return;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            for (AlertaClinica a : alertas) {
                em.persist(a);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public AlertaClinica buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(AlertaClinica.class, id);
        } finally {
            em.close();
        }
    }

    public List<AlertaClinica> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT a FROM AlertaClinica a ORDER BY a.fechaRegistro DESC", AlertaClinica.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<AlertaClinica> listarPorEvaluacion(Integer idEvaluacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM AlertaClinica a WHERE a.idEvaluacion = :id ORDER BY a.nivel DESC",
                    AlertaClinica.class)
                    .setParameter("id", idEvaluacion)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<AlertaClinica> listarPorPaciente(Integer idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM AlertaClinica a, EvaluacionClinica e WHERE a.idEvaluacion = e.idEvaluacion AND e.idPaciente = :idPaciente ORDER BY a.fechaRegistro DESC",
                    AlertaClinica.class)
                    .setParameter("idPaciente", idPaciente)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<AlertaClinica> listarAlertasActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM AlertaClinica a WHERE a.nivel IN ('SEVERO','MODERADO','LEVE') AND a.estado = 'ACTIVO' ORDER BY a.fechaRegistro DESC",
                    AlertaClinica.class)
                    .setMaxResults(50)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void atenderAlerta(Long idAlerta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            AlertaClinica a = em.find(AlertaClinica.class, idAlerta);
            if (a != null)
                a.setEstado("ATENDIDO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void eliminarLogico(Long idAlerta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            AlertaClinica a = em.find(AlertaClinica.class, idAlerta);
            if (a != null)
                a.setEstado("INACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public long contarAlertasSeveras() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(a) FROM AlertaClinica a WHERE a.nivel = 'SEVERO' AND a.estado = 'ACTIVO'", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
