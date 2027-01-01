package com.codemonk.common.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Starts the real PostgreSQL pgvector container. Skipped when Docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
class TestcontainersConfigPostgresContainerTest {

    @Container
    static final PostgreSQLContainer<?> postgres = TestcontainersConfig.postgresContainer();

    @Test
    @DisplayName("Should start PostgreSQL 16 with pgvector extension available")
    void shouldSupportPgvectorExtension() throws Exception {
        assertTrue(postgres.isRunning());

        ExecResult result = postgres.execInContainer(
                "psql",
                "-U", postgres.getUsername(),
                "-d", postgres.getDatabaseName(),
                "-c", "CREATE EXTENSION IF NOT EXISTS vector;"
        );

        assertEquals(0, result.getExitCode());
    }

    @Test
    @DisplayName("Should create an unstarted PostgreSQL container")
    void shouldCreatePostgresContainer() {
        try (PostgreSQLContainer<?> container = TestcontainersConfig.postgresContainer()) {
            assertFalse(container.isRunning());
        }
    }
}
