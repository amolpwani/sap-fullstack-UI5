# Quick Start Guide - H2 Database

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- SAP Business Application Studio (or local development environment)

## Starting the Application

### 1. Clean and Build
```bash
cd backend-cap-java/srv
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

The application will start on **port 8080**.

### 3. Verify H2 Database
The H2 database will be automatically created at:
```
backend-cap-java/srv/data/sqmdb.mv.db
```

## Accessing the Application

### OData Service Endpoints
- **Service Root:** http://localhost:8080/odata/v4/SQMService
- **Metadata:** http://localhost:8080/odata/v4/SQMService/$metadata
- **Items Collection:** http://localhost:8080/odata/v4/SQMService/Items

### H2 Console (Database Browser)
1. Open: http://localhost:8080/h2-console
2. Enter connection details:
   - **JDBC URL:** `jdbc:h2:file:./data/sqmdb`
   - **User Name:** `sa`
   - **Password:** (leave empty)
3. Click "Connect"

## Testing the Setup

### Test 1: Check Service Health
```bash
curl http://localhost:8080/odata/v4/SQMService
```

Expected: JSON response with service document

### Test 2: Retrieve Items
```bash
curl http://localhost:8080/odata/v4/SQMService/Items
```

Expected: JSON array with 3 sample items

### Test 3: Get Single Item
```bash
curl http://localhost:8080/odata/v4/SQMService/Items('550e8400-e29b-41d4-a716-446655440000')
```

Expected: JSON object with item details

### Test 4: Create New Item
```bash
curl -X POST http://localhost:8080/odata/v4/SQMService/Items \
  -H "Content-Type: application/json" \
  -d '{
    "ID": "550e8400-e29b-41d4-a716-446655440099",
    "MfgSiteCode": "SITE999",
    "ProtoTypeSiteCode": "PROTO999",
    "ShipFromSiteCode": "SHIP999",
    "MfgSiteName": "Test Manufacturing Site",
    "ProtoTypeSiteName": "Test Prototype Site",
    "ShipFromSiteName": "Test Shipping Site"
  }'
```

Expected: 201 Created with item details

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run H2-Specific Tests
```bash
mvn test -Dtest=H2DatabaseTest
```

### Expected Test Results
- ✓ Database connection test
- ✓ Schema validation tests
- ✓ CRUD operation tests
- ✓ Transaction tests
- ✓ End-to-end data flow tests

## Troubleshooting

### Port Already in Use
If port 8080 is already in use, you can change it in `application.yaml`:
```yaml
server:
  port: 8081  # or any available port
```

### Database File Locked
If you see "Database may be already in use", ensure:
1. Only one instance of the application is running
2. Close any H2 console connections
3. Delete `data/sqmdb.mv.db` and restart (will recreate with sample data)

### Schema Not Created
If tables are missing:
1. Check `application.yaml` has `spring.sql.init.mode: always`
2. Verify `schema.sql` and `data.sql` exist in `src/main/resources/`
3. Check application logs for SQL errors

## Sample Data

The application initializes with 3 sample items:

| ID | MfgSiteCode | ProtoTypeSiteCode | ShipFromSiteCode |
|----|-------------|-------------------|------------------|
| 550e8400-e29b-41d4-a716-446655440000 | SITE001 | PROTO001 | SHIP001 |
| 550e8400-e29b-41d4-a716-446655440001 | SITE002 | PROTO002 | SHIP002 |
| 550e8400-e29b-41d4-a716-446655440002 | SITE003 | PROTO003 | SHIP003 |

## Next Steps

1. ✅ Verify the application starts successfully
2. ✅ Test OData endpoints
3. ✅ Access H2 console and browse data
4. ✅ Run the test suite
5. 🔄 Integrate with frontend (UI5 application on port 3000)
6. 🔄 Deploy to SAP BAS environment
7. 🔄 Configure production database (HANA/PostgreSQL)

## Support

For issues or questions:
- Check `H2-MIGRATION.md` for detailed migration information
- Review `/Specs/Requirements.md` for complete specifications
- Check application logs in console output
