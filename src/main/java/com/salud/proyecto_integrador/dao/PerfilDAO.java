package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Perfil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PerfilDAO {

    public void guardar(Perfil perfil) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(perfil);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public Perfil buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Perfil.class, id);
        } finally { em.close(); }
    }

    public List<Perfil> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Perfil p ORDER BY p.nombrePerfil", Perfil.class).getResultList();
        } finally { em.close(); }
    }

    public List<Perfil> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Perfil p WHERE p.estado = 'ACTIVO' ORDER BY p.nombrePerfil", Perfil.class).getResultList();
        } finally { em.close(); }
    }

    public void actualizar(Perfil perfil) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(perfil);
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
            Perfil p = em.find(Perfil.class, id);
            if (p != null) p.setEstado("INACTIVO");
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
            Perfil p = em.find(Perfil.class, id);
            if (p != null) p.setEstado("ACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }
}
