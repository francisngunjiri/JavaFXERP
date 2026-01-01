# Setup & Installation Guide

## System Requirements

- **Operating System**: Linux, macOS, or Windows
- **Java**: JDK 17 or later
- **Maven**: 3.8 or later
- **MySQL**: 8.0 or later
- **RAM**: 2GB minimum (4GB recommended)
- **Disk**: 500MB for application + database

## Step-by-Step Installation

### Step 1: Install Java 17

**Linux (Ubuntu/Debian)**:
```bash
sudo apt-get update
sudo apt-get install openjdk-17-jdk
java -version  # Verify installation
```

**macOS**:
```bash
brew install openjdk@17
java -version  # Verify installation
```

**Windows**:
- Download from [Oracle JDK 17](https://www.oracle.com/java/technologies/downloads/#java17)
- Run installer and follow instructions
- Verify in Command Prompt: `java -version`

### Step 2: Install Maven

**Linux (Ubuntu/Debian)**:
```bash
sudo apt-get install maven
mvn -version  # Verify installation
```

**macOS**:
```bash
brew install maven
mvn -version  # Verify installation
```

**Windows**:
- Download from [Apache Maven](https://maven.apache.org/download.cgi)
- Extract to a folder (e.g., `C:\Program Files\apache-maven`)
- Add `<MAVEN_PATH>\bin` to PATH environment variable
- Verify in Command Prompt: `mvn -version`

### Step 3: Install MySQL

**Linux (Ubuntu/Debian)**:
```bash
sudo apt-get install mysql-server
sudo mysql_secure_installation  # Set root password
sudo systemctl start mysql
sudo systemctl enable mysql
```

**macOS**:
```bash
brew install mysql
brew services start mysql
mysql_secure_installation  # Set root password
```

**Windows**:
- Download MySQL Community Server from [mysql.com](https://dev.mysql.com/downloads/mysql/)
- Run installer with default settings
- MySQL will run as a service

**Verify MySQL**:
```bash
mysql -u root -p -e "SELECT 1;"  # Should return 1
```

### Step 4: Create Database

```bash
# Connect to MySQL
mysql -u root -p

# In MySQL prompt:
CREATE DATABASE IF NOT EXISTS erp_system;
USE erp_system;
-- Tables will be created automatically on first run
EXIT;
```

Or as a single command:
```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS erp_system;"
```

### Step 5: Configure Application

Create `.env` file in project root:

```bash
cd /path/to/JavaFXERP
cat > .env << EOF
DB_HOST=localhost
DB_PORT=3306
DB_NAME=erp_system
DB_USER=root
DB_PASSWORD=your_mysql_password
EOF
```

**Note**: Replace `your_mysql_password` with your actual MySQL root password.

### Step 6: Build Application

```bash
# Navigate to project
cd /path/to/JavaFXERP

# Clean and build
mvn clean package -DskipTests

# Expected output: BUILD SUCCESS
# Created: target/javafx-erp-1.0.0-shaded.jar
```

If build fails:
```bash
# Check Java version
java -version  # Should be 17+

# Check Maven version
mvn -version  # Should be 3.8+

# Force dependency download
mvn dependency:resolve

# Try building again
mvn clean package -DskipTests
```

### Step 7: Run Application

**Using JAR**:
```bash
java -jar target/javafx-erp-1.0.0-shaded.jar
```

**Using Maven**:
```bash
mvn javafx:run
```

**With custom database**:
```bash
DB_HOST=192.168.1.100 DB_PORT=3306 DB_NAME=erp_system \
DB_USER=root DB_PASSWORD=password \
java -jar target/javafx-erp-1.0.0-shaded.jar
```

## Troubleshooting

### Java Not Found

**Problem**: `Command 'java' not found` or similar

**Solution**:
```bash
# Find Java installation
which java
java -version

# If not found, reinstall Java 17
# Linux: sudo apt-get install openjdk-17-jdk
# macOS: brew install openjdk@17
```

### Maven Build Fails

**Problem**: `BUILD FAILURE` during `mvn clean package`

**Solutions**:
```bash
# 1. Check Java version
java -version  # Must be 17+

# 2. Force dependency download
mvn dependency:resolve
mvn clean package -DskipTests

# 3. Clear Maven cache
rm -rf ~/.m2/repository
mvn clean package -DskipTests

# 4. Check for compilation errors
mvn clean compile

# 5. Check for network issues
mvn help:active-profiles
```

### MySQL Connection Fails

**Problem**: `Access denied for user 'root'@'localhost'`

**Solutions**:
```bash
# 1. Verify MySQL is running
sudo systemctl status mysql  # Linux
brew services list          # macOS

# 2. Test connection
mysql -u root -p -e "SELECT 1;"

# 3. Reset MySQL password (Linux)
sudo mysqld_safe --skip-grant-tables &
mysql -u root
> FLUSH PRIVILEGES;
> ALTER USER 'root'@'localhost' IDENTIFIED BY 'new_password';
> EXIT;

# 4. Verify database exists
mysql -u root -p -e "SHOW DATABASES;" | grep erp_system
```

### Database Migration Fails

**Problem**: Application crashes with migration error

**Solution**:
```bash
# 1. Check if database exists
mysql -u root -p -e "USE erp_system; SHOW TABLES;"

# 2. Create database manually
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS erp_system;"

# 3. Check .env file
cat .env  # Verify credentials

# 4. Try running again
java -jar target/javafx-erp-1.0.0-shaded.jar
```

### Application Crashes on Startup

**Problem**: Window doesn't open or application closes immediately

**Solutions**:
```bash
# 1. Run with error output
java -jar target/javafx-erp-1.0.0-shaded.jar 2>&1

# 2. Check Java version
java -version  # Must be 17+

# 3. Check for display issues (Linux)
echo $DISPLAY  # Should show :0 or similar
export DISPLAY=:0
java -jar target/javafx-erp-1.0.0-shaded.jar

# 4. Try with verbose mode
java -verbose -jar target/javafx-erp-1.0.0-shaded.jar
```

### Performance Issues

**Problem**: Application is slow or freezes

**Solutions**:
```bash
# 1. Check MySQL performance
mysql -u root -p -e "SHOW STATUS LIKE 'Threads%';"

# 2. Monitor system resources
top  # or Task Manager on Windows

# 3. Check database size
mysql -u root -p -e "SELECT table_name, ROUND(data_length/1024/1024,2) FROM information_schema.tables WHERE table_schema='erp_system';"

# 4. Restart MySQL and application
sudo systemctl restart mysql
java -jar target/javafx-erp-1.0.0-shaded.jar
```

## Testing Installation

### Smoke Test

```bash
# Run smoke tests to verify everything works
DB_HOST=localhost DB_PORT=3306 DB_NAME=erp_system \
DB_USER=root DB_PASSWORD=your_password \
mvn -DskipTests -Dexec.mainClass=com.erpsystem.javafx.util.SmokeTester \
org.codehaus.mojo:exec-maven-plugin:3.1.0:java
```

**Expected output**:
```
[SmokeTester] Invoice saved: SMOKE-1767304896098 (id=70)
[SmokeTester] Payment saved: amount=1160.0 (id=10)
[SmokeTester] Payroll saved: employee=Smoke Test Employee month=2026-01 (id=1)
```

### Manual Testing

1. **Launch application**
   ```bash
   java -jar target/javafx-erp-1.0.0-shaded.jar
   ```

2. **Test Quick Invoice**
   - Click "Quick Invoice" tab
   - Add a new invoice
   - Verify invoice appears in list
   - Verify database entry: `mysql -u root -p erp_system -e "SELECT * FROM invoices;"`

3. **Test Quick Billing**
   - Click "Quick Billing" tab
   - Create a bill
   - Record a payment
   - Check balance due calculation

4. **Test Inventory**
   - Click "Inventory" tab
   - Add a product
   - Verify in database: `mysql -u root -p erp_system -e "SELECT * FROM products;"`

5. **Test Payroll**
   - Click "Payroll" tab
   - Select a month
   - Click "Process Payroll"
   - Verify payroll records created

## Development Setup

### IDE Setup

**IntelliJ IDEA**:
1. Open project folder
2. IntelliJ auto-detects pom.xml
3. Right-click pom.xml → "Run Maven" → clean package
4. Set up run configuration:
   - Main class: com.erpsystem.javafx.ERPApplication
   - VM options: `-p src/main/resources`

**VS Code**:
1. Install extensions:
   - Extension Pack for Java
   - Maven for Java
   - JavaFX Support (optional)
2. Open project folder
3. Terminal: `mvn clean package -DskipTests`

**Eclipse**:
1. File → Import... → Existing Maven Projects
2. Select JavaFXERP folder
3. Right-click project → Run As → Maven build
4. Set Goals: `clean package -DskipTests`

### Useful Commands

```bash
# Build without running tests
mvn clean package -DskipTests

# Build with tests
mvn clean package

# Compile only
mvn clean compile

# Run application with Maven
mvn javafx:run

# Run specific class
mvn exec:java -Dexec.mainClass="com.erpsystem.javafx.util.SmokeTester"

# Generate project documentation
mvn site

# Check for dependency updates
mvn versions:display-dependency-updates

# Analyze code quality
mvn checkstyle:check pmd:check spotbugs:check
```

## Environment Variables

The application reads these environment variables (or from `.env` file):

| Variable | Default | Description |
|----------|---------|-------------|
| DB_HOST | localhost | MySQL server hostname |
| DB_PORT | 3306 | MySQL server port |
| DB_NAME | erp_system | Database name |
| DB_USER | root | Database username |
| DB_PASSWORD | (empty) | Database password |

**Priority order** (first found wins):
1. OS environment variables
2. `.env` file in project root
3. Default values in code

## Database Backup & Restore

### Backup

```bash
# Backup entire database
mysqldump -u root -p erp_system > backup.sql

# Backup specific table
mysqldump -u root -p erp_system invoices > invoices_backup.sql

# Backup with date
mysqldump -u root -p erp_system > backup_$(date +%Y%m%d).sql
```

### Restore

```bash
# Restore database
mysql -u root -p erp_system < backup.sql

# Drop and recreate
mysql -u root -p -e "DROP DATABASE erp_system; CREATE DATABASE erp_system;"
mysql -u root -p erp_system < backup.sql
```

## Production Deployment

### Before Deployment

1. **Change MySQL password**
   ```bash
   mysql -u root -p
   > ALTER USER 'root'@'localhost' IDENTIFIED BY 'strong_password';
   > FLUSH PRIVILEGES;
   ```

2. **Update .env with production credentials**
   ```bash
   DB_HOST=prod.server.com
   DB_PORT=3306
   DB_USER=erp_app
   DB_PASSWORD=production_password
   ```

3. **Test with production database**
   ```bash
   java -jar target/javafx-erp-1.0.0-shaded.jar
   ```

### Deployment

```bash
# Copy JAR to server
scp target/javafx-erp-1.0.0-shaded.jar user@server:/opt/erp/

# Copy configuration
scp .env user@server:/opt/erp/

# SSH into server
ssh user@server

# Run application
cd /opt/erp
java -jar javafx-erp-1.0.0-shaded.jar
```

### Monitoring

```bash
# Check if application is running
ps aux | grep "javafx-erp"

# Monitor logs (if redirected)
tail -f erp.log

# Database status
mysql -u root -p -e "SHOW STATUS LIKE 'Threads%';"
mysql -u root -p -e "SELECT * FROM information_schema.processlist;"
```

## Support & Troubleshooting Resources

- **Java Documentation**: https://docs.oracle.com/en/java/javase/17/
- **Maven Guide**: https://maven.apache.org/guides/
- **JavaFX Docs**: https://gluonhq.com/products/javafx/
- **MySQL Manual**: https://dev.mysql.com/doc/
- **HikariCP Configuration**: https://github.com/brettwooldridge/HikariCP

## Next Steps

1. ✅ Install prerequisites
2. ✅ Create database
3. ✅ Configure .env file
4. ✅ Build application
5. ✅ Run smoke tests
6. ✅ Launch application
7. ⏭️ Create first invoice/bill
8. ⏭️ Process payroll
9. ⏭️ Review reports

For detailed feature documentation, see:
- [README.md](README.md) - Feature overview
- [ARCHITECTURE.md](ARCHITECTURE.md) - System design
- [CHANGELOG.md](CHANGELOG.md) - Version history
