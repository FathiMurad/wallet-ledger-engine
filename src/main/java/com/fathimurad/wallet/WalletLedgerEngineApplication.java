package com.fathimurad.wallet;

import java.time.Clock;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Main entry point for the Wallet Ledger Engine app.
 */
@SpringBootApplication
public class WalletLedgerEngineApplication {

    /**
     * Sets the JVM timezone to UTC and starts Spring Boot.
     */
    public static void main(String[] args) {
        // 1. Set UTC before Spring, HikariCP, or Flyway start
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        // 2. Start the app
        SpringApplication.run(WalletLedgerEngineApplication.class, args);
    }

    /**
     * Default UTC clock bean so services can inject it and tests can replace it.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
