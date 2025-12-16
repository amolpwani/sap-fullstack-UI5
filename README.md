# SAP UI5 Fullstack Application - SQM Site Code Management

A fullstack enterprise application with SAP Fiori Elements UI and CAP Java backend demonstrating site code management with value help functionality.

## Architecture

- **Frontend**: SAP Fiori Elements (List Report & Object Page) + Legacy Custom UI5
- **Backend**: SAP Cloud Application Programming (CAP) Java with OData V4
- **Database**: H2 Database (file-based, auto-initialized)
- **Port Configuration**: Backend on 5001, Frontend on 8081

## Project Structure

```
sqm-fullstack/
├── app/                       # Fiori Elements Applications
│   ├── index.cds              # App service exposure
│   └── items/                 # Items Fiori Elements App
│       ├── webapp/
│       │   ├── manifest.json  # App descriptor
│       │   ├── Component.js
│       │   ├── index.html
│       │   └── i18n/
│       ├── ui5.yaml           # UI5 tooling & proxy config
│       └── package.json
├── db/                        # Database Models
│   ├── schema.cds             # Entity definitions
│   └── package.json
├── srv/                       # Service Layer
│   ├── sqm-service.cds        # Service definitions
│   ├── sqm-service-ui.cds     # UI annotations
│   ├── pom.xml                # Maven configuration
│   └── src/
│       ├── main/
│       │   ├── java/          # Java handlers
│       │   │   └── com/example/
│       │   │       ├── Application.java
│       │   │       └── config/CorsConfig.java
│       │   └── resources/
│       │       ├── application.yaml
│       │       ├── schema.sql
│       │       ├── data.sql
│       │       └── edmx/      # Generated OData metadata
│       └── test/
├── frontend-ui5/              # Legacy Custom UI5 App
│   ├── webapp/
│   │   ├── controller/
│   │   ├── view/
│   │   └── manifest.json
│   ├── ui5.yaml
│   └── package.json
├── Specs/                     # Requirements & Documentation
│   ├── Requirements.md
│   ├── ChangeLog.md
│   └── Glossary.md
├── package.json               # Root package (CDS config)
├── pom.xml                    # Parent Maven POM
└── xs-security.json           # XSUAA security config
```

## Data Model

### Items Entity
- **ID**: UUID (auto-generated)
- **MfgSiteCode**: Manufacturing Site Code (String, required)
- **ProtoTypeSiteCode**: Prototype Site Code (String, required)
- **ShipFromSiteCode**: Ship From Site Code (String, required)
- **Managed Fields**: createdAt, createdBy, modifiedAt, modifiedBy

### SiteValueHelp Entity
- **Code**: Site Code (String, primary key)
- **Name**: Site Name (String)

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

### 1. Clone the Repository

```bash
git clone <repository-url>
cd sqm-fullstack
```

### 2. Install Dependencies

```bash
# Install root dependencies
npm install

# Install Fiori Elements app dependencies
cd app/items
npm install
cd ../..

# Install legacy UI dependencies (optional)
cd frontend-ui5
npm install
cd ..
```

### 3. Build the Backend

```bash
# Build CDS model
npx cds build --for java

# Build Java backend
cd srv
mvn clean install
cd ..
```

### 4. Start the Backend

```bash
cd srv
mvn spring-boot:run
```

The backend will start on **http://localhost:5001**

**Backend Endpoints:**
- OData Service: http://localhost:5001/odata/v4/SQMService/
- Items: http://localhost:5001/odata/v4/SQMService/Items
- SiteValueHelp: http://localhost:5001/odata/v4/SQMService/SiteValueHelp
- Metadata: http://localhost:5001/odata/v4/SQMService/$metadata

### 5. Start the Frontend

#### Option A: Fiori Elements App (Recommended)

```bash
cd app/items
npx ui5 serve --port 8081 --open index.html
```

Access at: **http://localhost:8081**

#### Option B: Legacy Custom UI

```bash
cd frontend-ui5
npx ui5 serve --port 3000 --open index.html
```

Access at: **http://localhost:3000**

## Features

### Fiori Elements Application
- **List Report**: Displays all items in a responsive table
- **Object Page**: Shows item details with facets
- **Value Help**: Dropdown selection for site codes
- **Search & Filter**: Built-in filtering capabilities
- **Responsive Design**: Works on desktop, tablet, and mobile

### Legacy Custom UI
- **Native HTML Dropdowns**: Custom implementation
- **CRUD Operations**: Create, Read, Update, Delete items
- **Value Help Integration**: Populated from backend service

## Development

### Rebuild After Schema Changes

When you modify `db/schema.cds` or `srv/*.cds` files:

```bash
# Stop the backend (Ctrl+C)

# Rebuild CDS model
npx cds build --for java

# Clean and rebuild backend
cd srv
mvn clean compile

# Delete old database (optional, for fresh data)
rm -rf data/

# Restart backend
mvn spring-boot:run
```

### Add New Fields

1. Update `db/schema.cds`
2. Update `srv/sqm-service-ui.cds` (add UI annotations)
3. Update `srv/src/main/resources/schema.sql`
4. Update `srv/src/main/resources/data.sql`
5. Rebuild: `npx cds build --for java`
6. Restart backend

### Database

The H2 database is file-based and stored in `srv/data/sqmdb.mv.db`. It's automatically created on first run with sample data from `data.sql`.

To reset the database:
```bash
cd srv
rm -rf data/
mvn spring-boot:run
```

## Testing

### Backend Tests

```bash
cd srv
mvn test
```

### Frontend Tests

```bash
cd app/items
npm test
```

## Deployment

### SAP BTP Cloud Foundry

1. Build the project:
```bash
npx cds build --production
cd srv
mvn clean package
```

2. Deploy:
```bash
cf push
```

### SAP BTP with MTA

```bash
mbt build
cf deploy mta_archives/sqm-fullstack_1.0.0.mtar
```

## Configuration

### Backend Port
Edit `srv/src/main/resources/application.yaml`:
```yaml
server:
  port: 5001
```

### Frontend Proxy
Edit `app/items/ui5.yaml`:
```yaml
server:
  customMiddleware:
    - name: fiori-tools-proxy
      configuration:
        backend:
          - path: /odata
            url: http://localhost:5001
```

### CORS Configuration
CORS is enabled for local development in `srv/src/main/java/com/example/config/CorsConfig.java`.

## Troubleshooting

### Backend won't start
- Check if port 5001 is already in use
- Verify Java 17+ is installed: `java -version`
- Check Maven installation: `mvn -version`
- Delete `srv/data/` and restart

### Frontend shows blank page
- Verify backend is running on port 5001
- Check browser console for errors (F12)
- Clear browser cache (Ctrl+Shift+Delete)
- Verify proxy configuration in `ui5.yaml`

### Database errors
- Delete `srv/data/` folder
- Rebuild: `npx cds build --for java`
- Restart backend

### Value Help not working
- Check `SiteValueHelp` data: http://localhost:5001/odata/v4/SQMService/SiteValueHelp
- Verify UI annotations in `srv/sqm-service-ui.cds`
- Check browser network tab for failed requests

## Sample Data

The application comes with 3 sample items:
- Item 1: SITE001, PROTO001, SHIP001
- Item 2: SITE002, PROTO002, SHIP002
- Item 3: SITE003, PROTO003, SHIP003

And 9 site codes in the value help (3 manufacturing, 3 prototype, 3 shipping).

## Technology Stack

- **SAP Cloud Application Programming Model (CAP)** - Business logic framework
- **SAP UI5 / Fiori Elements** - Frontend framework
- **OData V4** - RESTful protocol
- **Spring Boot** - Java application framework
- **H2 Database** - In-memory/file-based database
- **Maven** - Java build tool
- **Node.js** - JavaScript runtime
- **UI5 Tooling** - Development server

## References

- [SAP CAP Documentation](https://cap.cloud.sap/docs/)
- [SAP UI5 Documentation](https://ui5.sap.com/)
- [SAP Fiori Elements](https://ui5.sap.com/#/topic/03265b0408e2432c9571d6b3feb6b1fd)
- [OData V4 Specification](https://www.odata.org/documentation/)

## License

UNLICENSED - Private Project

## Support

For issues or questions, please check:
1. `/Specs/Requirements.md` - Detailed requirements
2. `/Specs/ChangeLog.md` - Change history
3. Backend logs in the terminal
4. Browser console (F12) for frontend errors

---

**Last Updated**: 2025-12-16
**Version**: 1.0.0
