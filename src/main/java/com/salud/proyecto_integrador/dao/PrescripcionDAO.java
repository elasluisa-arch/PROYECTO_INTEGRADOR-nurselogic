package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Prescripcion;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PrescripcionDAO {

    public void guardar(Prescripcion p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public Prescripcion buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Prescripcion.class, id);
        } finally { em.close(); }
    }

    public List<Prescripcion> listarPorEvaluacion(Integer idEvaluacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Prescripcion p WHERE p.idEvaluacion = :id AND p.estado = 'ACTIVO'",
                Prescripcion.class)
                .setParameter("id", idEvaluacion)
                .getResultList();
        } finally { em.close(); }
    }

    public List<Prescripcion> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Prescripcion p ORDER BY p.idPrescripcion DESC",
                Prescripcion.class)
                .getResultList();
        } finally { em.close(); }
    }

    public List<Prescripcion> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Prescripcion p WHERE p.estado = 'ACTIVO' ORDER BY p.idPrescripcion DESC",
                Prescripcion.class)
                .getResultList();
        } finally { em.close(); }
    }

    public void actualizar(Prescripcion p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void eliminarLogico(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Prescripcion p = em.find(Prescripcion.class, id);
            if (p != null) p.setEstado("INACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void eliminar(Integer id) {
        eliminarLogico(id);
    }

    public void reactivar(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Prescripcion p = em.find(Prescripcion.class, id);
            if (p != null) p.setEstado("ACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public List<Object[]> contarPacientesPorMedicamento() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = "SELECT m.nombre, COUNT(DISTINCT e.id_paciente) " +
                         "FROM prescripciones p " +
                         "JOIN medicamentos m ON p.id_medicamento = m.id_medicamento " +
                         "JOIN evaluaciones_clinicas e ON p.id_evaluacion = e.id_evaluacion " +
                         "GROUP BY m.nombre " +
                         "ORDER BY COUNT(DISTINCT e.id_paciente) DESC";
            return em.createNativeQuery(sql).getResultList();
        } finally { em.close(); }
    }
}

