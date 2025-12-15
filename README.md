# SAP UI5 Fullstack Application - SQM Dropdown Demo

A fullstack application with SAP UI5 frontend and CAP Java backend demonstrating site code management with value help dropdowns.

## Architecture

- **Frontend**: SAP UI5 application with native HTML dropdowns
- **Backend**: SAP Cloud Application Programming (CAP) Java with OData V4
- **Database**: SQLite (development) / H2 (alternative)
- **Mock Service**: JSON Server for additional test data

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
└── mock-service/              # JSON Server mock
    ├── db.json
    └── package.json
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
rm -f db.sqlite db.sqlite-shm db.sqlite-wal

# Start backend on port 8080
mvn clean spring-boot:run
```

Wait for: `Started Application in X.XXX seconds`

Backend will be available at: `http://localhost:8080`

#### 3. Start Frontend (Terminal 2)
```bash
cd frontend-ui5

# Install dependencies (first time only)
npm install

# Start UI5 dev server on port 3000
npm start
```

Frontend will be available at: `http://localhost:3000`

#### 4. (Optional) Start Mock Service (Terminal 3)
```bash
cd mock-service

# Install dependencies (first time only)
npm install

# Start JSON server
npm start
```

Mock service will be available at: `http://localhost:3001`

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
rm -f db.sqlite db.sqlite-shm db.sqlite-wal

# Start backend
mvn clean spring-boot:run
```

#### 3. Update Frontend Configuration (Terminal 2)

Edit `frontend-ui5/ui5.yaml` and update line 11 with your BAS workspace URL:

```yaml
baseUri: https://port8080-workspaces-ws-XXXXX.us10.trial.applicationstudio.cloud.sap/odata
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

### Backend (Port 8080)

- **Service Root**: `http://localhost:8080/odata/v4/SQMService/`
- **Metadata**: `http://localhost:8080/odata/v4/SQMService/$metadata`
- **Items Entity**: `http://localhost:8080/odata/v4/SQMService/Items`
- **Value Help**: `http://localhost:8080/odata/v4/SQMService/SiteValueHelp`

### Mock Service (Port 3001)

- **Sites**: `http://localhost:3001/sites`

## Features

### Frontend
- ✅ Three native HTML dropdowns for site selection
- ✅ Value help populated from backend OData service
- ✅ Save functionality to persist data
- ✅ Clear form functionality
- ✅ Responsive UI with SAP Fiori design

### Backend
- ✅ CAP Java with Spring Boot
- ✅ OData V4 service
- ✅ SQLite database (auto-initialized)
- ✅ CORS enabled for local development
- ✅ Sample data pre-loaded
- ✅ Virtual entity for value help

## Data Model

### Items Entity
```cds
entity Items {
  key ID : UUID;
  MfgSiteCode        : String(10) not null;
  ProtoTypeSiteCode  : String(10) not null;
  ShipFromSiteCode   : String(10) not null;
  MfgSiteName        : String(80);
  ProtoTypeSiteName  : String(80);
  ShipFromSiteName   : String(80);
}
```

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
| Backend | 8080 | `backend-cap-java/srv/src/main/resources/application.yaml` |
| Frontend | 3000 | `frontend-ui5/ui5.yaml` (default UI5 tooling) |
| Mock Service | 3001 | `mock-service/package.json` |

### Database Configuration

Located in `backend-cap-java/srv/src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:sqlite:db.sqlite
    driver-class-name: org.sqlite.JDBC
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
      data-locations: classpath:data.sql
```

## Troubleshooting

### Error: "no such table: SQMSERVICE_ITEMS"

**Solution**: Delete the database and restart the backend
```bash
cd backend-cap-java/srv
rm -f db.sqlite db.sqlite-shm db.sqlite-wal
mvn clean spring-boot:run
```

See `backend-cap-java/README-BAS.md` for more details.

### Error: Port already in use

**For Backend (8080)**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -ti:8080 | xargs kill -9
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

1. Verify backend is running: `curl http://localhost:8080/odata/v4/SQMService/Items`
2. Check `frontend-ui5/ui5.yaml` has correct `baseUri`
3. For BAS: Update `baseUri` with BAS workspace URL

### CORS Issues

The backend has CORS configured in `CorsConfig.java`. If you still face issues:
- Ensure both services are running
- Check browser console for specific CORS errors
- Verify the `baseUri` in `ui5.yaml` matches your backend URL

## Testing

### Test Backend Directly
```bash
# Get all items
curl http://localhost:8080/odata/v4/SQMService/Items

# Get value help
curl http://localhost:8080/odata/v4/SQMService/SiteValueHelp

# Create new item (POST)
curl -X POST http://localhost:8080/odata/v4/SQMService/Items \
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
5. Check backend data: `curl http://localhost:8080/odata/v4/SQMService/Items`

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
- **SQLite** 3.46.1
- **Maven** 3.x
- **Node.js** 18+

## License

This project is for educational and demonstration purposes.

## Author

**amolpwani**

## Repository

https://github.com/amolpwani/sap-fullstack-UI5
