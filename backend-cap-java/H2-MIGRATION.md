# H2 Database Migration Guide

## Overview
This document describes the migration from SQLite to H2 Database for SAP BAS compatibility.

**Reference:** REQ-1.0, REQ-1.1, REQ-1.2

## Why H2?
- SQLite does not work properly in SAP Business Application Studio (BAS)
- H2 is recommended for SAP CAP Java applications
- H2 provides better compatibility with Java ecosystem
- H2 supports file-based persistence for development
- H2 console available for debugging

## Changes Made

### 1. Maven Dependencies (pom.xml)
- **Removed:** `org.xerial:sqlite-jdbc:3.46.1.0`
- **Added:** `com.h2database:h2` (managed by Spring Boot)

### 2. Application Configuration (application.yaml)
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/sqmdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
```

**Key Configuration:**
- File-based storage: `./data/sqmdb` (persists between restarts)
- H2 Console enabled at: `http://localhost:8080/h2-console`
- Backend port: **8080**

### 3. Schema Changes (schema.sql)
SQLite to H2 type mappings:
- `TEXT` → `VARCHAR(n)` or `CLOB`
- `INTEGER` → `INTEGER`
- `TEXT` (timestamps) → `TIMESTAMP`

### 4. Data Initialization (data.sql)
- Changed from `INSERT OR IGNORE` to `MERGE INTO ... KEY(column)`
- H2's MERGE statement handles insert-or-update logic

## Database File Location
The H2 database files will be created in:
```
./data/sqmdb.mv.db
./data/sqmdb.trace.db (if tracing enabled)
```

**Note:** The `data/` directory is created automatically on first run.

## H2 Console Access

1. Start the application
2. Open browser: `http://localhost:8080/h2-console`
3. Connection settings:
   - **JDBC URL:** `jdbc:h2:file:./data/sqmdb`
   - **User Name:** `sa`
   - **Password:** (leave empty)

## Testing

Run the comprehensive test suite:
```bash
cd backend-cap-java/srv
mvn test -Dtest=H2DatabaseTest
```

Test coverage includes:
- Database connection verification
- Schema validation
- CRUD operations
- Transaction management
- End-to-end data flow

## Troubleshooting

### Issue: Database file locked
**Solution:** Ensure only one application instance is running. H2 file mode doesn't support multiple connections by default.

### Issue: Schema not created
**Solution:** Check that `spring.sql.init.mode=always` is set in application.yaml

### Issue: Data not persisting
**Solution:** Verify the database URL includes `;DB_CLOSE_ON_EXIT=FALSE`

### Issue: H2 Console not accessible
**Solution:** Ensure `spring.h2.console.enabled=true` and check firewall settings

## Migration Checklist

- [x] Update pom.xml dependencies
- [x] Update application.yaml configuration
- [x] Convert schema.sql to H2 syntax
- [x] Convert data.sql to H2 syntax
- [x] Create comprehensive test suite
- [x] Document migration process
- [ ] Test in SAP BAS environment
- [ ] Verify OData endpoints work
- [ ] Performance testing

## Rollback Plan

If you need to revert to SQLite:
1. Restore original pom.xml (SQLite dependency)
2. Restore original application.yaml (SQLite JDBC URL)
3. Restore original schema.sql and data.sql (SQLite syntax)
4. Delete `data/` directory
5. Run `mvn clean install`

## Performance Considerations

H2 is generally faster than SQLite for:
- Concurrent operations
- Complex queries
- Transaction processing

Expected response times (REQ NFR-1.0):
- Simple SELECT queries: < 10ms
- INSERT operations: < 20ms
- Complex JOINs: < 50ms

## References

- H2 Database Documentation: https://www.h2database.com/
- SAP CAP Java Documentation: https://cap.cloud.sap/docs/java/
- Spring Boot H2 Integration: https://docs.spring.io/spring-boot/docs/current/reference/html/data.html#data.sql.h2-web-console
