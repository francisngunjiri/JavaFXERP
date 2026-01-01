# Changelog

All notable changes to the JavaFX ERP System are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-01-02

### ✨ Added

#### Core Features
- ✅ **Quick Invoice Module** - Create, manage, and export invoices
  - Invoice creation with customer details
  - Multiple invoice items with quantity and tax
  - Automatic total and tax calculations
  - PDF export with professional formatting
  - HTML export fallback
  - Invoice history and search
  - Delete invoice functionality

- ✅ **Quick Billing Module** - Process bills and payments
  - Bill creation from existing invoices
  - Payment recording and tracking
  - Balance due calculation
  - Payment history per invoice
  - Multiple payment methods support (Cash, Check, Bank Transfer, Card)
  - Manual payment recording with reference tracking

- ✅ **Inventory Management Module**
  - Product catalog with code, name, category, and price
  - Stock level tracking
  - Add new products with automatic ID generation
  - Stock adjustment capabilities
  - Product list with filtering
  - Supplier information management

- ✅ **Accounting Module**
  - Ledger entry recording
  - Account filtering and search
  - Debit/credit transaction tracking
  - Description-based search
  - Transaction reference tracking
  - Ledger history view

- ✅ **Payroll Module** (NEW)
  - Employee payroll processing
  - Monthly payroll calculation
  - Automatic net pay computation (basic + allowances - deductions)
  - Employee salary history
  - Payroll status tracking
  - Month-based payroll retrieval
  - Employee-based payroll history
  - Duplicate prevention via database constraints

- ✅ **Dashboard Module**
  - Key business metrics overview
  - Sales statistics
  - Inventory status
  - Payroll summary
  - Quick navigation to modules

#### Database & Persistence
- ✅ **Invoice Persistence**
  - InvoiceDAO with full CRUD operations
  - Invoice items stored with parent relationship
  - Auto-increment ID generation
  - Query by invoice number and customer
  
- ✅ **Payment Persistence** (NEW)
  - PaymentDAO for payment records
  - Link payments to invoices via foreign key
  - Multiple payments per invoice support
  - Payment method and reference tracking
  - Query payments by invoice
  
- ✅ **Payroll Persistence** (NEW)
  - PayrollDAO with complete CRUD operations
  - Monthly payroll records storage
  - Employee payroll history
  - Unique constraint preventing duplicate payroll processing
  - Salary component breakdown storage
  
- ✅ **Product Persistence**
  - ProductDAO for product management
  - Product catalog storage
  - Stock level tracking
  - Category-based organization
  
- ✅ **Employee Persistence**
  - EmployeeDAO for employee data
  - Department and designation tracking
  - Salary structure storage
  - Employee contact information
  
- ✅ **Ledger Entry Persistence**
  - LedgerEntryDAO for accounting transactions
  - Account-based ledger organization
  - Debit/credit amount tracking
  - Transaction search capabilities

- ✅ **Automatic Database Migrations**
  - DatabaseMigration utility for schema expansion
  - Ledger entries table enhancement
  - Attendance table creation with constraints
  - Payments table creation
  - Payroll table creation
  - Automatic index creation for performance
  - Idempotent operations (safe to run multiple times)
  - Informative migration logging

#### Export & Reporting
- ✅ **PDF Invoice Export** (with HTML fallback)
  - Native PDF generation via Apache PDFBox
  - Invoice number, customer, items, totals
  - Professional formatting
  - HTML export if PDF generation fails
  - Browser preview capability

#### UI/UX
- ✅ **Tabbed Navigation**
  - Main navigation with sidebar
  - Module-based content area
  - Responsive layout
  - Collapsible sidebar (optional)

- ✅ **Data Tables**
  - Invoice list with columns
  - Payment history with amounts and methods
  - Product inventory with stock
  - Ledger entries with account and amounts
  - Payroll records with salary breakdown
  - Employee list with departments

- ✅ **Form Controls**
  - Input fields with validation
  - ComboBox for selections
  - DatePicker for date selection
  - Spinner for numeric input
  - TextArea for descriptions
  - Multiple selection options

- ✅ **Dialogs**
  - Add Product Dialog
  - Add Supplier Dialog
  - Add Invoice Dialog
  - Record Payment Dialog
  - Error and success alerts

- ✅ **Currency Formatting**
  - KSH (Kenyan Shilling) support
  - Automatic number formatting
  - Currency symbol display
  - Decimal precision

#### Utilities
- ✅ **Database Connection Pool**
  - HikariCP integration
  - Singleton pattern implementation
  - Automatic connection recycling
  - Connection timeout handling
  - Thread-safe access

- ✅ **Test Data Seeding**
  - TestDataSeeder for initial test data
  - Sample employees, customers, products
  - Automatic seeding on first run
  - Prevents duplicate seeding

- ✅ **Smoke Testing**
  - SmokeTester utility for end-to-end testing
  - Tests invoice creation and persistence
  - Tests payment recording and retrieval
  - Tests payroll processing and storage
  - Confirms database migrations
  - Validates complete workflow

#### Logging & Monitoring
- ✅ **SLF4J + Logback Integration**
  - Structured logging across application
  - Migration logging
  - DAO operation logging
  - Error stack traces
  - Informative debug messages

### 🔧 Technical Details

#### New Models
- `Payroll.java` - Monthly payroll record with salary components
- `Payment.java` - Payment tracking linked to invoices

#### New DAOs
- `PayrollDAO.java` - Complete payroll persistence operations
- `PaymentDAO.java` - Payment record persistence

#### Database Tables Created
1. `ledger_entries` (enhanced) - Accounting transactions
2. `attendance` - Employee attendance tracking
3. `payments` - Payment records (NEW)
4. `payroll` - Monthly payroll (NEW)

#### Database Indices Created
- `idx_payroll_month` - Fast month-based payroll queries
- `idx_payroll_employee` - Employee payroll history
- `idx_attendance_employee_date` - Attendance filtering
- `idx_ledger_account` - Account-based ledger searches
- `idx_attendance_date` - Date-based attendance queries
- `idx_ledger_document` - Document-based ledger searches
- `idx_ledger_status` - Status-based ledger filtering

#### Dependencies
- **JavaFX** 21.0.2 - UI Framework
- **MySQL Connector** 8.0.33 - Database Driver
- **HikariCP** 5.0.1 - Connection Pooling
- **Gson** 2.10.1 - JSON Serialization
- **Apache PDFBox** 2.0.29 - PDF Generation (NEW)
- **Apache Commons Lang** 3.14.0 - Utilities
- **SLF4J** 2.0.11 - Logging API
- **Logback** 1.4.14 - Logging Implementation
- **Maven** 3.8+ - Build Tool

### 📊 Testing & Validation
- ✅ Smoke tests confirm invoice persistence
- ✅ Smoke tests confirm payment persistence  
- ✅ Smoke tests confirm payroll persistence
- ✅ Compile with 0 errors, 36 source files
- ✅ All DAO operations verified
- ✅ Database migrations successful
- ✅ Build successful: `javafx-erp-1.0.0-shaded.jar`

### 📁 Documentation
- ✅ README.md - Feature overview and quick start
- ✅ ARCHITECTURE.md - System design and patterns
- ✅ SETUP.md - Installation and troubleshooting
- ✅ CHANGELOG.md - Version history (this file)
- ✅ PAYROLL_IMPLEMENTATION.md - Payroll module details
- ✅ .gitignore - Git ignore patterns

### 🔒 Security Features
- ✅ Prepared statements prevent SQL injection
- ✅ Foreign key constraints maintain referential integrity
- ✅ Unique constraints prevent duplicates
- ✅ Cascading deletes prevent orphaned records
- ✅ DECIMAL(15,2) for financial accuracy
- ✅ Timestamp tracking for audit trails
- ✅ Environment variable configuration (no hardcoded secrets)

### ⚙️ Build & Deployment
- ✅ Maven build system with shade plugin
- ✅ Single JAR deployment (javafx-erp-1.0.0-shaded.jar)
- ✅ Environment configuration via .env file
- ✅ Automatic database migration on startup
- ✅ Test data seeding on first run

### 📈 Performance
- ✅ HikariCP connection pooling (10 connections default)
- ✅ Prepared statements (pre-compiled queries)
- ✅ Strategic database indices
- ✅ Efficient ResultSet mapping
- ✅ Observable collections for UI updates
- ✅ Lazy loading pattern

### Known Limitations

- Single-user desktop application (no multi-user support)
- Local MySQL database only
- No backup/restore built-in (manual via mysqldump)
- No user authentication
- No role-based access control
- No encryption at rest

### Future Enhancements

#### Planned for v1.1
- [ ] User authentication and login
- [ ] Role-based access control (Admin, Manager, Accountant)
- [ ] Batch invoice creation
- [ ] Advanced reporting with charts
- [ ] Email invoice sending
- [ ] SMS payment reminders
- [ ] Expense tracking module

#### Planned for v1.2
- [ ] Multi-currency support (USD, EUR, GBP)
- [ ] Recurring invoices/bills
- [ ] Customer credit limits
- [ ] Automatic late payment reminders
- [ ] Fixed asset tracking
- [ ] Depreciation calculations
- [ ] Cost center allocation

#### Planned for v1.3
- [ ] Tax compliance reports (ITR, PF, ESI)
- [ ] Statutory reporting (GST, KRA)
- [ ] Bank reconciliation
- [ ] Cheque management
- [ ] Loan tracking
- [ ] Budget vs actual analysis
- [ ] Cash flow forecasting

#### Long-term (v2.0+)
- [ ] Web API for mobile/web clients
- [ ] Cloud database support (AWS RDS, Azure SQL)
- [ ] Multi-location support
- [ ] Supply chain management (SCM)
- [ ] Customer relationship management (CRM)
- [ ] Human resource management (HRM) expansion
- [ ] Business intelligence (BI) dashboards
- [ ] Mobile app (iOS/Android)

### Migration Notes

This is the initial release (v1.0.0). No migrations from previous versions.

### Contributors

- Francis Ngunjiri - Lead Developer

### Installation Notes

See [SETUP.md](SETUP.md) for detailed installation instructions.

### Support

For issues, questions, or feature requests, refer to:
- [ARCHITECTURE.md](ARCHITECTURE.md) - System design
- [SETUP.md](SETUP.md) - Troubleshooting
- [README.md](README.md) - Features overview

---

## Version History

### [Unreleased]

- Working on v1.1 features
- Performance optimization
- Additional testing

### [1.0.0] - 2026-01-02 ✅ RELEASED

**Status**: Feature Complete for Core Modules
- ✅ All core business modules implemented
- ✅ Database persistence verified
- ✅ Smoke tests passing
- ✅ Documentation complete
- ✅ Ready for production use
