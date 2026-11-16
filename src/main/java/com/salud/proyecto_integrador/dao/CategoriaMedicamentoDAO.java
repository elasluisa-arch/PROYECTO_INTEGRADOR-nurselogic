package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.CategoriaMedicamento;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CategoriaMedicamentoDAO {

    public void guardar(CategoriaMedicamento categoria) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(categoria);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<CategoriaMedicamento> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM CategoriaMedicamento c WHERE c.estado = 'ACTIVO' ORDER BY c.nombre", CategoriaMedicamento.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<CategoriaMedicamento> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM CategoriaMedicamento c ORDER BY c.nombre", CategoriaMedicamento.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public CategoriaMedicamento buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(CategoriaMedicamento.class, id);
        } finally {
            em.close();
        }
    }
}
