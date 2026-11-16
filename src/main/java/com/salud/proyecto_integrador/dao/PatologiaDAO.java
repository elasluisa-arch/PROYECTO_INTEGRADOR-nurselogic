package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Patologia;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PatologiaDAO {

    public void guardar(Patologia patologia) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(patologia);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void actualizar(Patologia patologia) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(patologia);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public Patologia buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Patologia.class, id);
        } finally { em.close(); }
    }

    public List<Patologia> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Patologia p ORDER BY p.tipo, p.nombre", Patologia.class)
                     .getResultList();
        } finally { em.close(); }
    }

    public List<Patologia> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Patologia p WHERE p.estado = 'ACTIVO' ORDER BY p.tipo, p.nombre", Patologia.class)
                     .getResultList();
        } finally { em.close(); }
    }

    public List<Patologia> buscar(String query) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String q = "%" + query.toLowerCase() + "%";
            return em.createQuery("SELECT p FROM Patologia p WHERE p.estado = 'ACTIVO' AND " +
                                  "(LOWER(p.nombre) LIKE :q OR LOWER(p.codigoCie) LIKE :q) " +
                                  "ORDER BY p.tipo, p.nombre", Patologia.class)
                     .setParameter("q", q)
                     .getResultList();
        } finally { em.close(); }
    }
}
