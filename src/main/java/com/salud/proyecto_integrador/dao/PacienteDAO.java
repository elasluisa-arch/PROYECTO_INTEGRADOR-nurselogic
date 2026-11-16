package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Paciente;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PacienteDAO {

    // ── GUARDAR ───────────────────────────────────────────
    public void guardar(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (paciente.getEstado() == null) paciente.setEstado("ACTIVO");
            em.persist(paciente);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────
    public Paciente buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try { return em.find(Paciente.class, id); }
        finally { em.close(); }
    }

    // ── BUSCAR POR CÉDULA ─────────────────────────────────
    public Paciente buscarPorCedula(String cedula) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Paciente> result = em.createQuery(
                            "SELECT p FROM Paciente p WHERE p.cedula = :cedula", Paciente.class)
                    .setParameter("cedula", cedula).getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    // ── LISTAR TODOS ──────────────────────────────────────
    public List<Paciente> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Paciente p ORDER BY p.apellidos, p.nombres", Paciente.class)
                    .getResultList();
        } finally { em.close(); }
    }

    // ── LISTAR ACTIVOS ────────────────────────────────────
    public List<Paciente> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Paciente p WHERE p.estado = 'ACTIVO' ORDER BY p.apellidos, p.nombres",
                    Paciente.class).getResultList();
        } finally { em.close(); }
    }

    // ── BUSCAR POR NOMBRE/CÉDULA/EMAIL ────────────────────────────
    public List<Paciente> buscarPorNombre(String termino) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String like = "%" + termino.toLowerCase() + "%";
            return em.createQuery(
                    "SELECT p FROM Paciente p WHERE LOWER(p.nombres) LIKE :t " +
                            "OR LOWER(p.apellidos) LIKE :t OR p.cedula LIKE :t " +
                            "OR LOWER(p.email) LIKE :t ORDER BY p.apellidos",
                    Paciente.class).setParameter("t", like).getResultList();
        } finally { em.close(); }
    }
    // ── BUSCAR POR CÉDULA PARCIAL (autocompletado) ────────
    public List<Paciente> buscarPorCedulaParcial(String parcial) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String like = parcial + "%";
            return em.createQuery(
                    "SELECT p FROM Paciente p WHERE p.cedula LIKE :c ORDER BY p.cedula",
                    Paciente.class).setParameter("c", like).setMaxResults(8).getResultList();
        } finally { em.close(); }
    }

    // ── ACTUALIZAR ────────────────────────────────────────
    public void actualizar(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(paciente);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── ELIMINACIÓN LÓGICA (Inactivar) ────────────────────
    public void eliminarLogico(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Paciente p = em.find(Paciente.class, id);
            if (p != null) p.setEstado("INACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── REACTIVAR ─────────────────────────────────────────
    public void reactivar(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Paciente p = em.find(Paciente.class, id);
            if (p != null) p.setEstado("ACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── VERIFICAR CÉDULA ÚNICA ────────────────────────────
    public boolean existeCedula(String cedula, Integer excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = excludeId == null
                    ? "SELECT COUNT(p) FROM Paciente p WHERE p.cedula = :c"
                    : "SELECT COUNT(p) FROM Paciente p WHERE p.cedula = :c AND p.idPaciente <> :id";
            var q = em.createQuery(jpql, Long.class).setParameter("c", cedula);
            if (excludeId != null) q.setParameter("id", excludeId);
            return q.getSingleResult() > 0;
        } finally { em.close(); }
    }

    // ── VERIFICAR EMAIL ÚNICO ──────────────────────────────
    public boolean existeEmail(String email, Integer excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = excludeId == null
                    ? "SELECT COUNT(p) FROM Paciente p WHERE p.email = :e"
                    : "SELECT COUNT(p) FROM Paciente p WHERE p.email = :e AND p.idPaciente <> :id";
            var q = em.createQuery(jpql, Long.class).setParameter("e", email);
            if (excludeId != null) q.setParameter("id", excludeId);
            return q.getSingleResult() > 0;
        } finally { em.close(); }
    }

    // ── VERIFICAR TELÉFONO ÚNICO ────────────────────────────
    public boolean existeTelefono(String telefono, Integer excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = excludeId == null
                    ? "SELECT COUNT(p) FROM Paciente p WHERE p.telefono = :t"
                    : "SELECT COUNT(p) FROM Paciente p WHERE p.telefono = :t AND p.idPaciente <> :id";
            var q = em.createQuery(jpql, Long.class).setParameter("t", telefono);
            if (excludeId != null) q.setParameter("id", excludeId);
            return q.getSingleResult() > 0;
        } finally { em.close(); }
    }

    // ── BUSCAR POR EMAIL ───────────────────────────────────
    public Paciente buscarPorEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Paciente> result = em.createQuery(
                            "SELECT p FROM Paciente p WHERE p.email = :email", Paciente.class)
                    .setParameter("email", email).getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    // ── CONTAR ────────────────────────────────────────────
    public long contarTodos()    { return contar(null); }
    public long contarActivos()  { return contar("ACTIVO"); }
    public long contarInactivos(){ return contar("INACTIVO"); }

    private long contar(String estado) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = estado == null
                    ? "SELECT COUNT(p) FROM Paciente p"
                    : "SELECT COUNT(p) FROM Paciente p WHERE p.estado = :e";
            var q = em.createQuery(jpql, Long.class);
            if (estado != null) q.setParameter("e", estado);
            return q.getSingleResult();
        } finally { em.close(); }
    }
}