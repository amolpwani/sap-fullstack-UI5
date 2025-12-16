# SAP UI5 Fullstack Application - SQM Dropdown Demo

A fullstack application with SAP UI5 frontend and CAP Java backend demonstrating site code management with value help dropdowns.

## Architecture

- **Frontend**: SAP UI5 application with native HTML dropdowns
- **Backend**: SAP Cloud Application Programming (CAP) Java with OData V4
- **Database**: H2 Database (file-based for SAP BAS compatibility)

## Project Structure

```
sqm-fullstack/
├── backend-cap-java/          # CAP Java backend
│   ├── db/                    # CDS data models
│   │   ├── schema.cds
│   │   └── data/              # Sample data (CSV)
│   ├── srv/                   # Service definitions & Java code
│   │   ├── service.cds
│   │   ├── pom.xml
│   │   └── src/main/
│       ├── java/              # Java handlers
│       └── resources/         # Configuration & SQL
├── frontend-ui5/              # SAP UI5 application
│   ├── webapp/
│   │   ├── controller/
│   │   ├── view/
│   │   └── manifest.json
│   ├── ui5.yaml               # UI5 tooling config
│   └── package.json
└── Specs/                     # Requirements & specifications
    ├── Requirements.md
    ├── ChangeLog.md
    └── Glossary.md
```

## Prerequisites

### For Local Development
- **Node.js** 18+ and npm
- **Java** 17+
- **Maven** 3.8+
- **Git**

### For SAP BAS
- SAP Business Application Studio account
- Full-Stack Cloud Application dev space

## Getting Started

### Local Development

#### 1. Clone the Repository
```bash
git clone git@github.com:amolpwani/sap-fullstack-UI5.git
cd sqm-fullstack
```

#### 2. Start Backend (Terminal 1)
```bash
cd backend-cap-java/srv

# First time: Delete old database if exists
rm -rf data/

# Start backend on port 5001
mvn clean spring-boot:run
```

Wait for: `Started Application in X.XXX seconds`

Backend will be available at: `http://localhost:5001`

#### 3. Start Frontend (Terminal 2)
```bash
cd frontend-ui5

# Install dependencies (first time only)
npm install

# Start UI5 dev server on port 3000
npm start
```

Frontend will be available at: `http://localhost:3000`

### SAP Business Application Studio

#### 1. Clone the Repository
```bash
git clone https://github.com/amolpwani/sap-fullstack-UI5.git
cd sqm-fullstack
```

#### 2. Start Backend (Terminal 1)
```bash
cd backend-cap-java/srv

# First time: Delete old database
rm -rf data/

# Start backend
mvn clean spring-boot:run
```

#### 3. Update Frontend Configuration (Terminal 2)

Edit `frontend-ui5/ui5.yaml` and update line 11 with your BAS workspace URL:

```yaml
baseUri: https://port5001-workspaces-ws-XXXXX.us10.trial.applicationstudio.cloud.sap/service
```

Replace `XXXXX` with your actual workspace ID from the BAS URL.

#### 4. Start Frontend
```bash
cd frontend-ui5
npm install  # First time only
npm start
```

#### 5. Access the Application
BAS will show the exposed port for the frontend. Click the URL to open the application.

## API Endpoints

### Backend (Port 5001)

- **Service Root**: `http://localhost:5001/service/sqm/`
- **Metadata**: `http://localhost:5001/service/sqm/$metadata`
- **Items Entity**: `http://localhost:5001/service/sqm/Items`
- **Value Help**: `http://localhost:5001/service/sqm/SiteValueHelp`
- **H2 Console**: `http://localhost:5001/h2-console`

## Features

### Frontend
- ✅ Three native HTML dropdowns for site selection
- ✅ Value help populated from backend OData service
- ✅ Save functionality to persist data
- ✅ Clear form functionality
- ✅ Responsive UI with SAP Fiori design

### Backend
- ✅ CAP Java with Spring Boot following SAP best practices
- ✅ OData V4 service with @path annotation
- ✅ H2 Database (file-based, auto-initialized)
- ✅ Managed entities with audit fields (createdAt, modifiedAt, createdBy, modifiedBy)
- ✅ CORS enabled for local development
- ✅ Sample data pre-loaded
- ✅ Virtual entity for value help (SiteValueHelp)
- ✅ H2 Console for database inspection

## Data Model

### Items Entity
```cds
entity Items : managed {
  key ID : UUID @(Core.Computed : true);
  MfgSiteCode        : String(10) not null;
  ProtoTypeSiteCode  : String(10) not null;
  ShipFromSiteCode   : String(10) not null;
  MfgSiteName        : String(80);
  ProtoTypeSiteName  : String(80);
  ShipFromSiteName   : String(80);
}
```

The `managed` aspect automatically adds:
- `createdAt`: Timestamp
- `createdBy`: String
- `modifiedAt`: Timestamp
- `modifiedBy`: String

### SiteValueHelp (Virtual Entity)
```cds
entity SiteValueHelp {
  key Code : String(10);
      Name : String(80);
}
```

## Configuration

### Port Configuration

| Service | Port | Configuration File |
|---------|------|-------------------|
| Backend | 5001 | `backend-cap-java/srv/src/main/resources/application.yaml` |
| Frontend | 3000 | `frontend-ui5/ui5.yaml` (default UI5 tooling) |

### Database Configuration

Located in `backend-cap-java/srv/src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/sqmdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
      data-locations: classpath:data.sql
  h2:
    console:
      enabled: true
      path: /h2-console
```

## Troubleshooting

### Error: Database initialization issues

**Solution**: Delete the H2 database and restart the backend
```bash
cd backend-cap-java/srv
rm -rf data/
mvn clean spring-boot:run
```

See `backend-cap-java/H2-MIGRATION.md` for more details.

### Error: Port already in use

**For Backend (5001)**:
```bash
# Windows
netstat -ano | findstr :5001
taskkill /PID <PID> /F

# Mac/Linux
lsof -ti:5001 | xargs kill -9
```

**For Frontend (3000)**:
```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <PID> /F

# Mac/Linux
lsof -ti:3000 | xargs kill -9
```

### Frontend cannot connect to backend

1. Verify backend is running: `curl http://localhost:5001/service/sqm/Items`
2. Check `frontend-ui5/ui5.yaml` has correct `baseUri`
3. For BAS: Update `baseUri` with BAS workspace URL (port 5001)

### CORS Issues

The backend has CORS configured in `CorsConfig.java`. If you still face issues:
- Ensure both services are running
- Check browser console for specific CORS errors
- Verify the `baseUri` in `ui5.yaml` matches your backend URL

## Testing

### Test Backend Directly
```bash
# Get all items
curl http://localhost:5001/service/sqm/Items

# Get value help
curl http://localhost:5001/service/sqm/SiteValueHelp

# Get metadata
curl http://localhost:5001/service/sqm/$metadata

# Create new item (POST)
curl -X POST http://localhost:5001/service/sqm/Items \
  -H "Content-Type: application/json" \
  -d '{
    "MfgSiteCode": "SITE004",
    "ProtoTypeSiteCode": "PROTO004",
    "ShipFromSiteCode": "SHIP004"
  }'
```

### Test Frontend
1. Open `http://localhost:3000` in browser
2. Select values from all three dropdowns
3. Click "Save" button
4. Verify success message appears
5. Check backend data: `curl http://localhost:5001/service/sqm/Items`

## Development

### Adding New Fields

1. Update `backend-cap-java/db/schema.cds`
2. Update `backend-cap-java/srv/src/main/resources/schema.sql`
3. Update `frontend-ui5/webapp/view/Main.view.xml`
4. Update `frontend-ui5/webapp/controller/Main.controller.js`

### Modifying Sample Data

Edit `backend-cap-java/srv/src/main/resources/data.sql` and restart the backend.

## Technologies Used

- **SAP UI5** 1.120+
- **SAP Cloud Application Programming Model (CAP)** 4.3.0
- **Spring Boot** 3.3.3
- **Java** 17
- **H2 Database** 2.x
- **Maven** 3.x
- **Node.js** 18+

## License

This project is for educational and demonstration purposes.

## Author

**amolpwani**

## Repository

https://github.com/amolpwani/sap-fullstack-UI5
