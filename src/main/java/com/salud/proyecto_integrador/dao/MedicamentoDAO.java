package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Medicamento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MedicamentoDAO {

    // Bloque de código asignado a cada categoría (MED-1XX, MED-2XX, etc.)
    private static final Map<Integer, Integer> BLOQUES_POR_CATEGORIA = new HashMap<>();
    static {
        BLOQUES_POR_CATEGORIA.put(1, 1);   // Analgésicos y Antipiréticos
        BLOQUES_POR_CATEGORIA.put(2, 2);   // Antibióticos
        BLOQUES_POR_CATEGORIA.put(13, 3);  // Corticoides
        BLOQUES_POR_CATEGORIA.put(3, 4);   // Antiinflamatorios (AINEs)
        BLOQUES_POR_CATEGORIA.put(14, 5);  // Antieméticos
        BLOQUES_POR_CATEGORIA.put(15, 6);  // Cardiovasculares
        BLOQUES_POR_CATEGORIA.put(16, 7);  // Antidiabéticos
        BLOQUES_POR_CATEGORIA.put(17, 8);  // Electrolitos y Soluciones
    }

    public void guardar(Medicamento medicamento) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(medicamento);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    public Medicamento buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Medicamento.class, id);
        } finally { em.close(); }
    }

    public Medicamento buscarPorCodigo(String codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Medicamento m WHERE m.codigo = :codigo",
                            Medicamento.class)
                    .setParameter("codigo", codigo)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally { em.close(); }
    }

    public List<Medicamento> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Medicamento m JOIN FETCH m.categoria "
                                    + "WHERE m.estado = 'ACTIVO' ORDER BY m.categoria.nombre, m.nombre",
                            Medicamento.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<Medicamento> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medicamento m LEFT JOIN FETCH m.categoria WHERE m.estado = 'ACTIVO' ORDER BY m.nombre", Medicamento.class)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<Medicamento> buscarPorNombre(String termino) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Medicamento m JOIN FETCH m.categoria WHERE LOWER(m.nombre) LIKE :t ORDER BY m.nombre",
                            Medicamento.class)
                    .setParameter("t", "%" + termino.toLowerCase() + "%")
                    .getResultList();
        } finally { em.close(); }
    }

    public void actualizar(Medicamento medicamento) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(medicamento);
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
            Medicamento m = em.find(Medicamento.class, id);
            if (m != null) m.setEstado("INACTIVO");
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
            Medicamento m = em.find(Medicamento.class, id);
            if (m != null) m.setEstado("ACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    /**
     * Genera el siguiente código disponible según el bloque de la categoría
     * (ej. MED-101, MED-102... para Analgésicos; MED-201, MED-202... para Antibióticos).
     */
    public String generarSiguienteCodigo(Integer idCategoria) {
        int bloque = BLOQUES_POR_CATEGORIA.getOrDefault(idCategoria, 9);
        int inicio = bloque * 100;

        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<String> codigos = em.createQuery(
                            "SELECT m.codigo FROM Medicamento m WHERE m.codigo LIKE :patron",
                            String.class)
                    .setParameter("patron", "MED-" + bloque + "__")
                    .getResultList();

            int maxNumero = inicio;
            for (String codigo : codigos) {
                try {
                    int numero = Integer.parseInt(codigo.replace("MED-", ""));
                    if (numero > maxNumero) {
                        maxNumero = numero;
                    }
                } catch (NumberFormatException ignored) {}
            }

            int siguiente = (maxNumero == inicio) ? inicio + 1 : maxNumero + 1;
            return "MED-" + siguiente;
        } finally {
            em.close();
        }
    }
}