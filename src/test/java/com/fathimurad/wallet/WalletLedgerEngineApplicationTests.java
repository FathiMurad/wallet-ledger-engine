package com.fathimurad.wallet;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Smoke test to make sure the app starts with PostgreSQL 16 and Flyway.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class WalletLedgerEngineApplicationTests {

    @Test
    void contextLoads() {
    }
}
