package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.CalculoFarmacologico;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CalculoFarmacologicoDAO {

    public void guardar(CalculoFarmacologico calculo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(calculo);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public CalculoFarmacologico buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(CalculoFarmacologico.class, id);
        } finally { em.close(); }
    }

    public List<CalculoFarmacologico> listarPorPaciente(Integer idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM CalculoFarmacologico c WHERE c.idPaciente = :id ORDER BY c.fechaRegistro DESC",
                    CalculoFarmacologico.class)
                    .setParameter("id", idPaciente)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<CalculoFarmacologico> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM CalculoFarmacologico c ORDER BY c.fechaRegistro DESC",
                    CalculoFarmacologico.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public long contarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM CalculoFarmacologico c", Long.class).getSingleResult();
        } finally { em.close(); }
    }
}
