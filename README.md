# SQM Full-Stack Sample (CAP Java + UI5)

This bundle contains **three** folders:

1. `backend-cap-java`  - CAP backend (OData V4) with:
   - `Items` entity stored in local SQLite
   - `SiteValueHelp` virtual entity which fetches dropdown values from an external mock service

2. `frontend-ui5`      - SAPUI5 freestyle UI:
   - 3 searchable dropdowns bound to `SiteValueHelp`
   - Save creates an `Items` row

3. `mock-service`      - json-server mock returning `[{Code, Name}]`

## Prerequisites
- Node.js 18+
- Java 17+
- Maven 3.9+
- SAP CDS tooling (`npm i -g @sap/cds-dk`)

## Run locally (Cursor)
### Step A: start mock service
```bash
cd mock-service
npm i
npm start
# http://localhost:4010/sites
```

### Step B: start CAP backend
> Terminal 2
```bash
cd backend-cap-java
npm i
# run CAP Java using Maven (recommended)
cd srv
mvn -q spring-boot:run
# OData: http://localhost:4004/odata/v4/SQMService/
```

### Step C: start UI5 app
> Terminal 3
```bash
cd frontend-ui5
npm i
npm start
# UI opens; proxy will call backend at http://localhost:4004
```

## Deploy to SAP BAS / BTP (high level)
- Import the folders into BAS as separate projects.
- Backend:
  - Replace sqlite with HANA Cloud (or managed db) and deploy as MTA / CF app (standard CAP flow).
- Frontend:
  - Build (`npm run build`) and deploy to HTML5 Applications Repository (or launchpad).

## Notes
- External mock base URL can be changed via env var:
  - `SITE_MOCK_BASE_URL=http://localhost:4010`
