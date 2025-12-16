# Requirements (System Spec)
**Owner:** Development Team
**Last Updated:** 2025-12-16 22:30:00

## 1. Overview
SQM Full-Stack enterprise-grade CAP application with Java backend and Fiori Elements frontend following SAP CAP best practices from cloud-cap-risk-management-ext-service-s4hc-suppliers-ui-java reference. Uses H2 Database for local development, modular structure with authorization framework, and standard Fiori Elements UI.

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

### REQ-2.0: CAP Best Practices Alignment
- **RATIONALE:** Follow SAP CAP conventions from cloud-cap-risk-management reference project for maintainability, consistency, and alignment with SAP standards.
- **ACCEPTANCE:**
  - Schema uses `managed` aspect from @sap/cds/common for audit fields (createdAt, modifiedAt, createdBy, modifiedBy)
  - Proper namespace structure (sqm.db for database entities)
  - Service follows CAP naming conventions with @path annotation (@path: 'service/sqm')
  - Service uses 'my' alias convention for imports (using { sqm.db as my })
  - Backend runs on port 5001 (per development standards)
  - Frontend runs on port 3000
  - All OData endpoints follow /service/sqm/ pattern

### REQ-2.1: Remove Mock Service Dependency
- **RATIONALE:** Mock service is redundant as backend SiteValueHelp entity provides all value help data. Removing it simplifies architecture and reduces maintenance overhead.
- **ACCEPTANCE:**
  - mock-service folder and all its contents deleted
  - No references to mock-service in code, configuration, or documentation
  - Frontend loads all dropdown data from backend SiteValueHelp entity
  - README updated to remove mock-service instructions and port references
  - .gitignore updated to remove mock-service specific entries
  - Application functions correctly without mock-service

### REQ-3.0: Enterprise Project Structure
- **RATIONALE:** Implement enterprise-grade project structure following cloud-cap-risk-management reference for production readiness and maintainability.
- **ACCEPTANCE:**
  - Root package.json with CDS configuration present
  - Parent pom.xml with dependency management
  - Modular structure (db/, srv/, app/)
  - db/package.json for database module
  - app/ directory with Fiori Elements applications
  - Clear separation of concerns

### REQ-3.1: Authorization Framework
- **RATIONALE:** Implement role-based access control framework for enterprise security requirements.
- **ACCEPTANCE:**
  - xs-security.json defines roles (ItemViewer, ItemManager)
  - Service entities have @restrict annotations
  - ItemViewer role: READ access only
  - ItemManager role: Full CRUD access
  - XSUAA integration configured in package.json
  - xs-app.json configures route authentication
  - Framework ready for activation (works without auth in local dev)

### REQ-3.2: Fiori Elements Application
- **RATIONALE:** Provide standard SAP Fiori UX with declarative UI generation from annotations, reducing custom code and improving maintainability.
- **ACCEPTANCE:**
  - app/items/ Fiori Elements application created
  - ListReport template for browsing items
  - ObjectPage template for item details
  - UI annotations in items-service-ui.cds
  - Value help annotations for site codes
  - Draft support enabled (@odata.draft.enabled)
  - Responsive design (desktop, tablet, phone)
  - i18n support for labels
  - Cross-navigation ready

### REQ-3.3: UI Annotations
- **RATIONALE:** Define UI metadata declaratively for automatic Fiori Elements generation.
- **ACCEPTANCE:**
  - items-service-ui.cds file created
  - SelectionFields for list page filters
  - LineItem for table columns
  - HeaderInfo for object page header
  - FieldGroup for form layout
  - Field labels and descriptions
  - ValueList annotations for dropdowns
  - All fields properly annotated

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
- **Inputs:** HTTP requests to /service/sqm/*
- **Outputs:** JSON responses with Items and SiteValueHelp data
- **Errors:** 404 for not found, 500 for server errors
- **Service Root:** http://localhost:5001/service/sqm/
- **Metadata:** http://localhost:5001/service/sqm/$metadata

## 5. Data & Schemas

### SCH-1.0: Items Entity (with managed aspect)
- ID: VARCHAR (UUID format), PRIMARY KEY, computed
- MfgSiteCode: VARCHAR(10), NOT NULL
- ProtoTypeSiteCode: VARCHAR(10), NOT NULL
- ShipFromSiteCode: VARCHAR(10), NOT NULL
- MfgSiteName: VARCHAR(80)
- ProtoTypeSiteName: VARCHAR(80)
- ShipFromSiteName: VARCHAR(80)
- createdAt: TIMESTAMP (from managed aspect)
- createdBy: VARCHAR(255) (from managed aspect)
- modifiedAt: TIMESTAMP (from managed aspect)
- modifiedBy: VARCHAR(255) (from managed aspect)

### SCH-2.0: SiteValueHelp Virtual Entity
- CODE: VARCHAR, PRIMARY KEY
- NAME: VARCHAR

## 6. Dependencies & Constraints
- Java 17
- Spring Boot 3.3.3
- CAP Java SDK 4.3.0
- H2 Database 2.x
- Maven build system
- Node.js 18+ (for frontend)
- SAP UI5 1.120+
- Backend port: 5001
- Frontend port: 3000
- Service path: /service/sqm/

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
- Q-1: Should H2 console be enabled for debugging? — Status: Answered (Yes, enabled at /h2-console)
- Q-2: Should we keep SQLite configuration as a profile option? — Status: Answered (No, full migration to H2)
- Q-3: What is the data migration strategy if existing SQLite data needs to be preserved? — Status: Answered (Fresh start with sample data, old SQLite data archived)
