package com.salud.proyecto_integrador.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Pre-inicializa la conexión a la BD cuando Tomcat arranca la aplicación,
 * en vez de esperar a que el primer usuario haga login.
 * Así el login es instantáneo.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("[NurseLogic] Iniciando aplicación...");
        long inicio = System.currentTimeMillis();
        try {
            // Forzar la carga de JPAUtil → crea el EntityManagerFactory ahora
            JPAUtil.getEntityManager().close();
            long ms = System.currentTimeMillis() - inicio;
            System.out.println("[NurseLogic] ✅ Base de datos lista en " + ms + " ms");
        } catch (Exception e) {
            System.err.println("[NurseLogic] ⚠ Error al conectar con la BD: " + e.getMessage());
            System.err.println("[NurseLogic] La aplicación funcionará pero el primer login será lento.");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JPAUtil.shutdown();
        System.out.println("[NurseLogic] Aplicación detenida.");
    }
}
