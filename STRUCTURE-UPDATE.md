# Project Structure Update

## Overview
The project has been restructured to match the standard SAP CAP Java + Fiori Elements architecture, following the reference project `cloud-cap-risk-management-ext-service-s4hc-suppliers-ui-java`.

## New Structure

```
sqm-fullstack/
├── db/                          # Database layer
│   ├── schema.cds              # Entity definitions with managed aspect
│   └── package.json            # DB module dependencies
│
├── srv/                         # Service layer
│   ├── sqm-service.cds         # Service definition with @restrict
│   ├── sqm-service-ui.cds      # UI annotations for Fiori Elements
│   ├── pom.xml                 # Java backend build configuration
│   └── src/
│       └── main/
│           ├── java/           # Java handlers and configuration
│           │   └── com/example/
│           │       ├── Application.java
│           │       ├── config/CorsConfig.java
│           │       └── handlers/ValueHelpHandler.java
│           └── resources/
│               ├── application.yaml
│               ├── data.sql
│               └── schema.sql
│
├── app/                         # UI layer
│   ├── index.cds               # Imports all app annotations
│   └── items/                  # Fiori Elements app
│       ├── annotations.cds     # App-specific annotations
│       ├── package.json
│       ├── ui5.yaml
│       └── webapp/
│           ├── manifest.json
│           ├── Component.js
│           └── i18n/
│
├── frontend-ui5/                # Legacy custom UI (working)
│   └── webapp/
│
├── package.json                 # Root package with CDS configuration
├── pom.xml                      # Parent POM for multi-module build
└── xs-security.json             # XSUAA security configuration
```

## Key Changes

### 1. Database Layer (`db/`)
- **Created at root level** (was in `backend-cap-java/db/`)
- Contains `schema.cds` with entity definitions
- Uses `managed` aspect from `@sap/cds/common` for audit fields

### 2. Service Layer (`srv/`)
- **Java backend now directly in `srv/`** (was in `backend-cap-java/srv/`)
- CDS files at root of `srv/` folder:
  - `sqm-service.cds` - Service definition with authorization
  - `sqm-service-ui.cds` - UI annotations for Fiori Elements
- Java code in `src/main/java/`
- Resources in `src/main/resources/`

### 3. App Layer (`app/`)
- `index.cds` imports all app annotations
- Each app has its own folder with `annotations.cds`
- Fiori Elements app in `app/items/`

### 4. CDS Build Process
- CDS files are now at project root level
- Maven build compiles CDS models from `db/` and `srv/`
- Generated files go to `srv/src/main/resources/edmx/`
- UI annotations are now included in the CSN model

## Benefits

1. **Standard Structure**: Matches SAP CAP best practices
2. **Better Separation**: Clear separation of db, srv, and app layers
3. **Fiori Elements Support**: UI annotations properly compiled into metadata
4. **Enterprise Ready**: Structure supports deployment to SAP BTP
5. **Maintainable**: Easier to understand and maintain

## Build Commands

### Full Build
```bash
# From project root
npx cds build
mvn clean install
```

### Start Backend
```bash
cd srv
mvn spring-boot:run
```

### Start Fiori Elements UI
```bash
cd app/items
npm start
```

### Start Legacy Custom UI
```bash
cd frontend-ui5
npm start
```

## Ports

- Backend (CAP Java): http://localhost:5001
- Legacy Custom UI: http://localhost:8082 (working)
- Fiori Elements: http://localhost:8081

## Migration Notes

- Old `backend-cap-java/` folder can be removed after verification
- CDS files in `srv/src/main/resources/` are no longer used (generated from root CDS)
- UI annotations are now properly compiled into OData metadata

