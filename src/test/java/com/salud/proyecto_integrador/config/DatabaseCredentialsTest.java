package com.salud.proyecto_integrador.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseCredentialsTest {
    @Test
    void requiresANonBlankPassword() {
        assertThrows(IllegalStateException.class, () -> DatabaseCredentials.properties(null));
        assertThrows(IllegalStateException.class, () -> DatabaseCredentials.properties("  "));
    }

    @Test
    void passesPasswordToJpaWithoutChangingIt() {
        assertEquals(" test password ", DatabaseCredentials.properties(" test password ")
                .get("jakarta.persistence.jdbc.password"));
    }
}
