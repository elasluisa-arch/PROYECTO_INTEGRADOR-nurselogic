package com.salud.proyecto_integrador.dao;

import com.salud.proyecto_integrador.config.JPAUtil;
import com.salud.proyecto_integrador.model.Usuario;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

public class UsuarioDAO {

    private static final int MAX_INTENTOS   = 3;
    private static final int MINUTOS_BLOQUEO = 15;

    // ── GUARDAR (nuevo) ────────────────────────────────────
    public void guardar(Usuario usuario) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── BUSCAR POR ID ──────────────────────────────────────
    public Usuario buscarPorId(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Usuario> result = em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.idUsuario = :id",
                            Usuario.class)
                    .setParameter("id", id).getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    // ── BUSCAR POR NOMBRE DE USUARIO ─────────────────────
    public Usuario buscarPorNombreUsuario(String nombreUsuario) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Usuario> result = em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.usuario = :u",
                            Usuario.class)
                    .setParameter("u", nombreUsuario).getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally { em.close(); }
    }

    // ── LISTAR TODOS ───────────────────────────────────────
    public List<Usuario> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u ORDER BY u.nombreCompleto",
                    Usuario.class).getResultList();
        } finally { em.close(); }
    }

    // ── LISTAR ACTIVOS ─────────────────────────────────────
    public List<Usuario> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.estado = 'ACTIVO' ORDER BY u.nombreCompleto",
                    Usuario.class).getResultList();
        } finally { em.close(); }
    }

    // ── AUTENTICAR con control de intentos ────────────────
    public Usuario autenticar(String nombreUsuario, String password)
            throws CuentaBloqueadaException {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Usuario> lista = em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.usuario = :u",
                            Usuario.class)
                    .setParameter("u", nombreUsuario)
                    .getResultList();

            if (lista.isEmpty()) return null;

            Usuario u = lista.get(0);

            if (u.estaBloqueado()) {
                long minutosRestantes = java.time.Duration.between(
                        LocalDateTime.now(), u.getBloqueadoHasta()).toMinutes() + 1;
                throw new CuentaBloqueadaException(
                        "Cuenta bloqueada por " + minutosRestantes + " minuto(s). " +
                                "Contacte al Administrador para desbloquearla.");
            }

            if (!"ACTIVO".equals(u.getEstado())) return null;

            boolean passwordCorrecta = hashSHA256(password).equals(u.getPasswordHash());

            em.getTransaction().begin();
            if (passwordCorrecta) {
                u.setIntentosFallidos(0);
                u.setBloqueadoHasta(null);
                u.setUltimaVezFallido(null);
                em.merge(u);
                em.getTransaction().commit();
                return u;
            } else {
                int intentos = u.getIntentosFallidos() + 1;
                u.setIntentosFallidos(intentos);
                u.setUltimaVezFallido(LocalDateTime.now());

                if (intentos >= MAX_INTENTOS) {
                    u.setBloqueadoHasta(LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
                    em.merge(u);
                    em.getTransaction().commit();
                    throw new CuentaBloqueadaException(
                            "Cuenta bloqueada por " + MINUTOS_BLOQUEO + " minutos " +
                                    "después de " + MAX_INTENTOS + " intentos fallidos. " +
                                    "Contacte al Administrador.");
                }

                em.merge(u);
                em.getTransaction().commit();
                return null;
            }

        } finally { em.close(); }
    }

    // ── DESBLOQUEAR cuenta (solo Admin) ───────────────────
    public void desbloquear(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Usuario u = em.find(Usuario.class, id);
            if (u != null) {
                u.setIntentosFallidos(0);
                u.setBloqueadoHasta(null);
                u.setUltimaVezFallido(null);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── RESETEAR CONTRASEÑA (solo Admin) ──────────────────
    public void resetearPassword(Integer id, String nuevaPassword) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Usuario u = em.find(Usuario.class, id);
            if (u != null) {
                u.setPasswordHash(hashSHA256(nuevaPassword));
                u.setIntentosFallidos(0);
                u.setBloqueadoHasta(null);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── ACTUALIZAR ─────────────────────────────────────────
    public void actualizar(Usuario usuario) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(usuario);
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
            Usuario u = em.find(Usuario.class, id);
            if (u != null) u.setEstado("INACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── ELIMINACIÓN FÍSICA (Borrar definitivamente) ───────
    public void eliminar(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Usuario u = em.find(Usuario.class, id);
            if (u != null) em.remove(u);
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
            Usuario u = em.find(Usuario.class, id);
            if (u != null) u.setEstado("ACTIVO");
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally { em.close(); }
    }

    // ── VERIFICAR username único ───────────────────────────
    public boolean existeUsuario(String username, Integer excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = excludeId == null
                    ? "SELECT COUNT(u) FROM Usuario u WHERE u.usuario = :u"
                    : "SELECT COUNT(u) FROM Usuario u WHERE u.usuario = :u AND u.idUsuario <> :id";
            var q = em.createQuery(jpql, Long.class).setParameter("u", username);
            if (excludeId != null) q.setParameter("id", excludeId);
            return q.getSingleResult() > 0;
        } finally { em.close(); }
    }

    // ── HASH SHA-256 ───────────────────────────────────────
    public static String hashSHA256(String input) {
        if (input == null) return null;
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("Error en hash", e);
        }
    }

    public static String hashPassword(String plain) { return hashSHA256(plain); }

    // ── EXCEPCIÓN INTERNA ──────────────────────────────────
    public static class CuentaBloqueadaException extends Exception {
        public CuentaBloqueadaException(String msg) { super(msg); }
    }
}