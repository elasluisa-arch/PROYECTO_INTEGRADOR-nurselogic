package com.salud.proyecto_integrador.config;

import java.util.Map;

final class DatabaseCredentials {
    private DatabaseCredentials() {}

    static Map<String, String> properties(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Configure la variable de entorno NURSELOGIC_DB_PASSWORD.");
        }
        return Map.of("jakarta.persistence.jdbc.password", password);
    }
}
