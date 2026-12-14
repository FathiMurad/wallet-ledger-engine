package com.fathimurad.wallet;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Verifies that the Spring application context loads cleanly against
 * an isolated PostgreSQL 16 Testcontainers instance.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class WalletLedgerEngineApplicationTests {

    /**
     * Ensures the application context and Flyway initialization succeed.
     */
    @Test
    void contextLoads() {
    }
}
