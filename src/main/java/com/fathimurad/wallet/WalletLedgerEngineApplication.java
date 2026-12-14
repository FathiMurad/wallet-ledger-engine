package com.fathimurad.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Wallet Ledger Engine application.
 *
 * <p>Provides a double-entry bookkeeping core with transactional outbox
 * event publishing, idempotent request processing, and external clearing
 * reconciliation.</p>
 */
@SpringBootApplication
public class WalletLedgerEngineApplication {

    /**
     * Boots the Spring application context.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(WalletLedgerEngineApplication.class, args);
    }
}
