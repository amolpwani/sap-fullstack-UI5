# SAP BAS Deployment Instructions

## Database Initialization Issue Fix

If you encounter the error: `no such table: SQMSERVICE_ITEMS`, follow these steps:

### Solution 1: Delete and Recreate Database (Recommended for BAS)

1. **Stop the running application** (if it's running)
   ```bash
   # Press Ctrl+C in the terminal where the app is running
   ```

2. **Delete the existing SQLite database**
   ```bash
   cd backend-cap-java/srv
   rm -f db.sqlite db.sqlite-shm db.sqlite-wal
   ```

3. **Restart the application**
   ```bash
   mvn clean spring-boot:run
   ```

   The database will be automatically recreated with the correct schema and sample data.

### Solution 2: Manual Database Initialization

If Solution 1 doesn't work, manually initialize the database:

1. **Install SQLite** (if not already available in BAS)
   ```bash
   # Check if sqlite3 is available
   sqlite3 --version
   ```

2. **Create and initialize the database**
   ```bash
   cd backend-cap-java/srv
   
   # Remove old database
   rm -f db.sqlite
   
   # Create new database and run schema
   sqlite3 db.sqlite < src/main/resources/schema.sql
   sqlite3 db.sqlite < src/main/resources/data.sql
   ```

3. **Verify the tables were created**
   ```bash
   sqlite3 db.sqlite "SELECT name FROM sqlite_master WHERE type='table';"
   ```

   You should see:
   - SQMSERVICE_ITEMS
   - SQMSERVICE_SITEVALUEHELP

4. **Restart the application**
   ```bash
   mvn spring-boot:run
   ```

### Solution 3: Use H2 Database Instead (Alternative)

If SQLite continues to cause issues in BAS, you can switch to H2 database:

1. **Update `pom.xml`** - Replace SQLite dependency with H2:
   ```xml
   <dependency>
       <groupId>com.h2database</groupId>
       <artifactId>h2</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

2. **Update `application.yaml`**:
   ```yaml
   spring:
     datasource:
       url: jdbc:h2:mem:testdb
       driver-class-name: org.h2.Driver
   ```

## Verify the Fix

After restarting, test the endpoint:

```bash
curl http://localhost:8080/odata/v4/SQMService/Items
```

You should see the sample data returned without errors.

## Files Modified

- `srv/src/main/resources/schema.sql` - Added SQMSERVICE_ITEMS table creation
- `srv/src/main/resources/data.sql` - Added sample data initialization
- `srv/src/main/resources/application.yaml` - Added data.sql to initialization
- `db/data/sqm.db-Items.csv` - Sample data in CAP format (for reference)
