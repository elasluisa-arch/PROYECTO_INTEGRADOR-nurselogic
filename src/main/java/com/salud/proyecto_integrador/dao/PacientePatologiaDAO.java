package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.PacientePatologia;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PacientePatologiaDAO {

    public void guardar(PacientePatologia relacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(relacion);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void actualizar(PacientePatologia relacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(relacion);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void eliminarFisico(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            PacientePatologia rel = em.find(PacientePatologia.class, id);
            if (rel != null) {
                em.remove(rel);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public List<PacientePatologia> buscarPorPaciente(Integer idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT pp FROM PacientePatologia pp JOIN FETCH pp.patologia " +
                "WHERE pp.paciente.idPaciente = :id ORDER BY pp.fechaDiagnostico DESC", PacientePatologia.class)
                .setParameter("id", idPaciente)
                .getResultList();
        } finally { em.close(); }
    }

    public List<Object[]> contarPacientesPorPatologia() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT pp.patologia.nombre, COUNT(DISTINCT pp.paciente.idPaciente) " +
                "FROM PacientePatologia pp GROUP BY pp.patologia.nombre ORDER BY COUNT(pp.paciente.idPaciente) DESC", Object[].class)
                .getResultList();
        } finally { em.close(); }
    }
}
