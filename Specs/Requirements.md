# Requirements (System Spec)
**Owner:** Development Team
**Last Updated:** 2025-12-16 00:00:00

## 1. Overview
SQM Full-Stack application with CAP Java backend and UI5 frontend. The backend requires migration from SQLite to H2 Database for SAP BAS compatibility.

## 2. Functional Requirements

### REQ-1.0: Database Migration to H2
- **RATIONALE:** SQLite is not working properly in SAP Business Application Studio (BAS) environment. H2 Database provides better compatibility and is recommended for SAP CAP Java applications.
- **ACCEPTANCE:**
  - H2 Database dependency is added to pom.xml
  - SQLite dependency is removed from pom.xml
  - Application starts successfully with H2 configuration
  - All existing entities (Items, SiteValueHelp) are created in H2
  - Data can be inserted and retrieved from H2 database
  - OData service endpoints work correctly with H2

### REQ-1.1: H2 Configuration
- **RATIONALE:** H2 should be configured for file-based persistence to maintain data between restarts, suitable for development in BAS.
- **ACCEPTANCE:**
  - H2 runs in embedded file-based mode
  - Database file is stored in project directory
  - H2 console is accessible for debugging (optional)
  - Connection pool is properly configured

### REQ-1.2: Schema Compatibility
- **RATIONALE:** Existing SQLite schema must be converted to H2-compatible SQL syntax.
- **ACCEPTANCE:**
  - All tables are created successfully in H2
  - Data types are H2-compatible (VARCHAR instead of TEXT)
  - Primary keys and constraints work correctly
  - CAP outbox tables are created for framework compatibility

## 3. Non-Functional Requirements

### NFR-1.0: Performance
- H2 database operations should respond within 100ms for simple queries
- Connection pool should handle concurrent requests efficiently

### NFR-2.0: Compatibility
- Must work in SAP Business Application Studio environment
- Must be compatible with CAP Java SDK 4.3.0
- Must work with Spring Boot 3.3.3

### NFR-3.0: Development Experience
- Database should persist data between application restarts
- Clear error messages for database connection issues
- Easy to reset/reinitialize database for testing

## 4. Interfaces / APIs

### IF-1.0: Database Connection
- **Inputs:** H2 JDBC URL, driver class, schema/data initialization scripts
- **Outputs:** Active database connection pool
- **Errors:** Connection failures, schema initialization errors

### IF-2.0: OData Service Endpoints
- **Inputs:** HTTP requests to /odata/v4/SQMService/*
- **Outputs:** JSON responses with Items data
- **Errors:** 404 for not found, 500 for server errors

## 5. Data & Schemas

### SCH-1.0: Items Entity
- ID: VARCHAR (UUID format)
- MfgSiteCode: VARCHAR(10), NOT NULL
- ProtoTypeSiteCode: VARCHAR(10), NOT NULL
- ShipFromSiteCode: VARCHAR(10), NOT NULL
- MfgSiteName: VARCHAR(80)
- ProtoTypeSiteName: VARCHAR(80)
- ShipFromSiteName: VARCHAR(80)

### SCH-2.0: SiteValueHelp Virtual Entity
- CODE: VARCHAR, PRIMARY KEY
- NAME: VARCHAR

## 6. Dependencies & Constraints
- Java 17
- Spring Boot 3.3.3
- CAP Java SDK 4.3.0
- H2 Database 2.x
- Maven build system
- Backend port: 8080

## 7. Test Strategy

### Unit Tests
- Test H2 datasource configuration bean creation
- Test connection pool initialization
- Test schema validation

### Integration Tests
- Test Items entity CRUD operations
- Test SiteValueHelp data retrieval
- Test transaction management
- Test CAP framework integration with H2

### E2E Test Cases
1. **Happy Path:**
   - Start application with H2 configuration
   - Access OData metadata endpoint
   - Create new Item via POST request
   - Retrieve Items via GET request
   - Update Item via PATCH request
   - Delete Item via DELETE request

2. **Edge Cases:**
   - Start with empty database (schema auto-creation)
   - Start with existing database file (data persistence)
   - Handle concurrent requests
   - Handle invalid data types

3. **Error Scenarios:**
   - Invalid database URL
   - Missing schema file
   - Duplicate primary key insertion
   - Database file permission issues

## 8. Open Questions
- Q-1: Should H2 console be enabled for debugging? — Status: Open (Recommend: Yes for development)
- Q-2: Should we keep SQLite configuration as a profile option? — Status: Open (Recommend: No, full migration)
- Q-3: What is the data migration strategy if existing SQLite data needs to be preserved? — Status: Open
