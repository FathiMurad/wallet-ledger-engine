package com.fathimurad.wallet;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * Shared Testcontainers setup that starts PostgreSQL 16.15 for tests
 * with separate owner (Flyway) and least-privilege app roles.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    private static final String POSTGRES_IMAGE = "postgres:16.15-alpine";
    private static final String DB_NAME = "wallet_ledger";
    private static final String OWNER_USER = "ledger_owner";
    private static final String OWNER_PASSWORD = "test_owner_password";
    private static final String APP_USER = "ledger_app";
    private static final String APP_PASSWORD = "test_app_password";

    @Bean
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(POSTGRES_IMAGE)
            .withDatabaseName(DB_NAME)
            .withUsername("postgres")
            .withPassword("test_postgres_password")
            .withEnv("OWNER_DB_USER", OWNER_USER)
            .withEnv("OWNER_DB_PASSWORD", OWNER_PASSWORD)
            .withEnv("APP_DB_USER", APP_USER)
            .withEnv("APP_DB_PASSWORD", APP_PASSWORD)
            .withCopyFileToContainer(
                MountableFile.forHostPath("docker/initdb/01-create-app-role.sh", 0755),
                "/docker-entrypoint-initdb.d/01-create-app-role.sh");
    }

    @Bean
    DynamicPropertyRegistrar databaseProperties(PostgreSQLContainer postgresContainer) {
        return registry -> {
            // Runtime datasource uses the least-privilege app role
            registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
            registry.add("spring.datasource.username", () -> APP_USER);
            registry.add("spring.datasource.password", () -> APP_PASSWORD);

            // Flyway migrations use the non-superuser owner role
            registry.add("spring.flyway.url", postgresContainer::getJdbcUrl);
            registry.add("spring.flyway.user", () -> OWNER_USER);
            registry.add("spring.flyway.password", () -> OWNER_PASSWORD);
        };
    }
}
