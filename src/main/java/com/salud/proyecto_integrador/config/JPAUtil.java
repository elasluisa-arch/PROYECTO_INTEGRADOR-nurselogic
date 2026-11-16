package com.salud.proyecto_integrador.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    private static EntityManagerFactory emf;

    static {
        try {
            long inicio = System.currentTimeMillis();
            emf = Persistence.createEntityManagerFactory("nurselogicPU",
                    DatabaseCredentials.properties(System.getenv("NURSELOGIC_DB_PASSWORD")));
            long ms = System.currentTimeMillis() - inicio;
            System.out.println("[JPAUtil] EntityManagerFactory creado en " + ms + " ms");
        } catch (Exception e) {
            System.err.println("[JPAUtil] *** ERROR al crear EntityManagerFactory ***");
            System.err.println("[JPAUtil] Verifique que MySQL esté corriendo y la BD 'nurselogic' exista.");
            System.err.println("[JPAUtil] Detalle: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    public static EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException(
                "EntityManagerFactory no está disponible. Verifique la conexión a MySQL.");
        }
        return emf.createEntityManager();
    }

    /** Cierra el EMF al apagar la aplicación (puede llamarse desde un ServletContextListener) */
    public static void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("[JPAUtil] EntityManagerFactory cerrado.");
        }
    }
}