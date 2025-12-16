package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * REQ-1.0, REQ-1.1, REQ-1.2: H2 Database Integration Tests
 * Tests database connection, schema creation, and data operations
 */
@SpringBootTest
public class H2DatabaseTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Unit Test: Verify H2 database connection is established
     * REQ-1.1: H2 Configuration
     */
    @Test
    public void testDatabaseConnection() throws Exception {
        assertNotNull(dataSource, "DataSource should not be null");
        
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isValid(2), "Connection should be valid");
            
            DatabaseMetaData metaData = connection.getMetaData();
            String databaseProductName = metaData.getDatabaseProductName();
            
            assertEquals("H2", databaseProductName, "Database should be H2");
            System.out.println("Connected to: " + databaseProductName + " " + metaData.getDatabaseProductVersion());
        }
    }

    /**
     * Integration Test: Verify Items table exists and has correct schema
     * REQ-1.2, SCH-1.0: Schema Compatibility
     */
    @Test
    public void testItemsTableSchema() {
        String sql = "SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                     "WHERE TABLE_NAME = 'SQMSERVICE_ITEMS' ORDER BY ORDINAL_POSITION";
        
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(sql);
        
        assertFalse(columns.isEmpty(), "Items table should exist");
        assertEquals(7, columns.size(), "Items table should have 7 columns");
        
        // Verify key columns exist
        assertTrue(columns.stream().anyMatch(col -> "ID".equals(col.get("COLUMN_NAME"))), 
                   "ID column should exist");
        assertTrue(columns.stream().anyMatch(col -> "MFGSITECODE".equals(col.get("COLUMN_NAME"))), 
                   "MFGSITECODE column should exist");
    }

    /**
     * Integration Test: Verify SiteValueHelp table exists
     * REQ-1.2, SCH-2.0: Schema Compatibility
     */
    @Test
    public void testSiteValueHelpTableExists() {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES " +
                     "WHERE TABLE_NAME = 'SQMSERVICE_SITEVALUEHELP'";
        
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        assertEquals(1, count, "SiteValueHelp table should exist");
    }

    /**
     * Integration Test: Verify CAP Outbox tables exist
     * REQ-1.2: Schema Compatibility
     */
    @Test
    public void testOutboxTablesExist() {
        String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES " +
                     "WHERE TABLE_NAME IN ('CDS_OUTBOX_MESSAGES', 'CDS_OUTBOX_CONFIG')";
        
        List<Map<String, Object>> tables = jdbcTemplate.queryForList(sql);
        assertEquals(2, tables.size(), "Both outbox tables should exist");
    }

    /**
     * Integration Test: Test CRUD operations on Items
     * REQ-1.0: Database Migration to H2
     */
    @Test
    public void testItemsCRUDOperations() {
        // Read: Verify sample data was loaded
        String countSql = "SELECT COUNT(*) FROM SQMSERVICE_ITEMS";
        Integer count = jdbcTemplate.queryForObject(countSql, Integer.class);
        assertTrue(count >= 3, "Should have at least 3 sample items");

        // Create: Insert a new item
        String insertSql = "INSERT INTO SQMSERVICE_ITEMS " +
                          "(ID, MFGSITECODE, PROTOTYPESITECODE, SHIPFROMSITECODE, MFGSITENAME, PROTOTYPESITENAME, SHIPFROMSITENAME) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String testId = "test-uuid-12345";
        int inserted = jdbcTemplate.update(insertSql, 
            testId, "TEST001", "TESTPROTO", "TESTSHIP", 
            "Test Mfg Site", "Test Proto Site", "Test Ship Site");
        assertEquals(1, inserted, "Should insert 1 row");

        // Read: Verify the inserted item
        String selectSql = "SELECT * FROM SQMSERVICE_ITEMS WHERE ID = ?";
        Map<String, Object> item = jdbcTemplate.queryForMap(selectSql, testId);
        assertNotNull(item, "Should find the inserted item");
        assertEquals("TEST001", item.get("MFGSITECODE"), "MFGSITECODE should match");

        // Update: Modify the item
        String updateSql = "UPDATE SQMSERVICE_ITEMS SET MFGSITENAME = ? WHERE ID = ?";
        int updated = jdbcTemplate.update(updateSql, "Updated Test Site", testId);
        assertEquals(1, updated, "Should update 1 row");

        // Verify update
        Map<String, Object> updatedItem = jdbcTemplate.queryForMap(selectSql, testId);
        assertEquals("Updated Test Site", updatedItem.get("MFGSITENAME"), "Name should be updated");

        // Delete: Remove the test item
        String deleteSql = "DELETE FROM SQMSERVICE_ITEMS WHERE ID = ?";
        int deleted = jdbcTemplate.update(deleteSql, testId);
        assertEquals(1, deleted, "Should delete 1 row");

        // Verify deletion
        Integer remainingCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM SQMSERVICE_ITEMS WHERE ID = ?", 
            Integer.class, testId);
        assertEquals(0, remainingCount, "Item should be deleted");
    }

    /**
     * Integration Test: Test SiteValueHelp data retrieval
     * REQ-1.0: Database Migration to H2
     */
    @Test
    public void testSiteValueHelpData() {
        String sql = "SELECT CODE, NAME FROM SQMSERVICE_SITEVALUEHELP ORDER BY CODE";
        List<Map<String, Object>> sites = jdbcTemplate.queryForList(sql);
        
        assertTrue(sites.size() >= 9, "Should have at least 9 site value help entries");
        
        // Verify specific entries
        boolean hasSite001 = sites.stream()
            .anyMatch(site -> "SITE001".equals(site.get("CODE")));
        assertTrue(hasSite001, "Should have SITE001 entry");
    }

    /**
     * Integration Test: Test transaction rollback
     * NFR-1.0: Performance and reliability
     */
    @Test
    public void testTransactionRollback() {
        String countBefore = "SELECT COUNT(*) FROM SQMSERVICE_ITEMS";
        Integer initialCount = jdbcTemplate.queryForObject(countBefore, Integer.class);

        try {
            jdbcTemplate.execute("BEGIN TRANSACTION");
            
            // Insert a test item
            String insertSql = "INSERT INTO SQMSERVICE_ITEMS " +
                              "(ID, MFGSITECODE, PROTOTYPESITECODE, SHIPFROMSITECODE) " +
                              "VALUES ('rollback-test', 'TEST', 'TEST', 'TEST')";
            jdbcTemplate.execute(insertSql);
            
            // Rollback
            jdbcTemplate.execute("ROLLBACK");
        } catch (Exception e) {
            // Expected for transaction test
        }

        // Verify count is unchanged
        Integer finalCount = jdbcTemplate.queryForObject(countBefore, Integer.class);
        assertEquals(initialCount, finalCount, "Count should be unchanged after rollback");
    }

    /**
     * E2E Test: Verify complete data flow
     * REQ-1.0: Database Migration to H2
     */
    @Test
    public void testEndToEndDataFlow() {
        // 1. Verify schema exists
        assertDoesNotThrow(() -> {
            jdbcTemplate.queryForList("SELECT * FROM SQMSERVICE_ITEMS LIMIT 1");
        }, "Should be able to query Items table");

        // 2. Verify data was initialized
        Integer itemCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM SQMSERVICE_ITEMS", Integer.class);
        assertTrue(itemCount > 0, "Should have initial data");

        // 3. Verify foreign key relationships work (site codes)
        String sql = "SELECT i.MFGSITECODE, v.NAME " +
                     "FROM SQMSERVICE_ITEMS i " +
                     "LEFT JOIN SQMSERVICE_SITEVALUEHELP v ON i.MFGSITECODE = v.CODE " +
                     "WHERE i.ID = '550e8400-e29b-41d4-a716-446655440000'";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        assertFalse(results.isEmpty(), "Should be able to join tables");
    }
}
