package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.ParametrosVitales;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ParametrosVitalesDAO {

    public ParametrosVitales buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try { return em.find(ParametrosVitales.class, id); }
        finally { em.close(); }
    }

    public ParametrosVitales buscarPorCodigo(String codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<ParametrosVitales> result = em.createQuery(
                    "SELECT p FROM ParametrosVitales p WHERE p.codigo = :codigo AND (p.estado = 'ACTIVO' OR p.activo = 1)",
                    ParametrosVitales.class)
                    .setParameter("codigo", codigo)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    public List<ParametrosVitales> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM ParametrosVitales p WHERE p.estado = 'ACTIVO' OR p.activo = 1 ORDER BY p.nombre",
                    ParametrosVitales.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<ParametrosVitales> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM ParametrosVitales p ORDER BY p.nombre", ParametrosVitales.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public void guardar(ParametrosVitales param) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (param.getEstado() == null) param.setEstado("ACTIVO");
            param.setActivo((byte) 1);
            em.persist(param);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void actualizar(ParametrosVitales param) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(param);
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
            ParametrosVitales p = em.find(ParametrosVitales.class, id);
            if (p != null) {
                p.setEstado("INACTIVO");
                p.setActivo((byte) 0);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public void reactivar(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            ParametrosVitales p = em.find(ParametrosVitales.class, id);
            if (p != null) {
                p.setEstado("ACTIVO");
                p.setActivo((byte) 1);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }
}

