package com.fathimurad.wallet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.TimeZone;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies context startup and PostgreSQL role separation.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class WalletLedgerEngineApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoads() {
    }

    @Test
    void runtimeConnectionUsesLeastPrivilegeAppRole() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT current_user")) {
            assertTrue(rs.next());
            assertEquals("ledger_app", rs.getString(1));
        }

        assertRoleHasNoElevatedPrivileges("ledger_app");

        SQLException ex = assertThrows(SQLException.class, () -> {
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE unauthorized_test (id INT)");
            }
        });
        assertEquals("42501", ex.getSQLState());
    }

    @Test
    void flywayHistoryOwnedByNonSuperuserOwnerRole() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                 "SELECT tableowner FROM pg_tables WHERE schemaname = 'public' AND tablename = 'flyway_schema_history'");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("ledger_owner", rs.getString(1));
        }

        assertRoleHasNoElevatedPrivileges("ledger_owner");
    }

    @Test
    void jvmAndDatabaseUseUtcTimezone() throws SQLException {
        assertEquals("UTC", TimeZone.getDefault().getID());

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT current_setting('TimeZone')")) {
            assertTrue(rs.next());
            assertEquals("UTC", rs.getString(1));
        }
    }


    private void assertRoleHasNoElevatedPrivileges(String roleName) throws SQLException {
        String sql = """
                SELECT rolsuper, rolcreatedb, rolcreaterole, rolreplication, rolbypassrls
                FROM pg_roles
                WHERE rolname = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertFalse(rs.getBoolean("rolsuper"));
                assertFalse(rs.getBoolean("rolcreatedb"));
                assertFalse(rs.getBoolean("rolcreaterole"));
                assertFalse(rs.getBoolean("rolreplication"));
                assertFalse(rs.getBoolean("rolbypassrls"));
            }
        }
    }
}
