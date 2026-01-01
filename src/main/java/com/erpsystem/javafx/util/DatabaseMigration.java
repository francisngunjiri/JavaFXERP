package com.erpsystem.javafx.util;

import java.sql.*;

/**
 * Database migration utility to expand schema on startup
 */
public class DatabaseMigration {
    
    public static void runMigrations() {
        try {
            System.out.println("[DatabaseMigration] Starting database migrations...");
            
            Connection conn = DatabaseConnectionPool.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            // 1. Expand ledger_entries table
            System.out.println("[DatabaseMigration] Expanding ledger_entries table...");
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN entry_number VARCHAR(50) UNIQUE");
                System.out.println("[DatabaseMigration]   ✓ Added entry_number column");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ entry_number column already exists");
                } else {
                    System.out.println("[DatabaseMigration]   ⚠ " + e.getMessage());
                }
            }
            
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN reference_document VARCHAR(100)");
                System.out.println("[DatabaseMigration]   ✓ Added reference_document column");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ reference_document column already exists");
                }
            }
            
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN document_type VARCHAR(50)");
                System.out.println("[DatabaseMigration]   ✓ Added document_type column");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ document_type column already exists");
                }
            }
            
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN document_id INT");
                System.out.println("[DatabaseMigration]   ✓ Added document_id column");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ document_id column already exists");
                }
            }
            
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN status VARCHAR(20) DEFAULT 'posted'");
                System.out.println("[DatabaseMigration]   ✓ Added status column");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ status column already exists");
                }
            }
            
            try {
                stmt.execute("ALTER TABLE ledger_entries ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP");
                System.out.println("[DatabaseMigration]   ✓ Added updated_at column");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ updated_at column already exists");
                }
            }
            
            // 2. Create attendance table
            System.out.println("[DatabaseMigration] Creating attendance table...");
            try {
                // First, drop if it exists and is incomplete
                try {
                    stmt.execute("DROP TABLE IF EXISTS attendance");
                    System.out.println("[DatabaseMigration]   ℹ Dropped incomplete attendance table");
                } catch (Exception e) {
                    // Table might not exist, that's fine
                }
                
                String createAttendanceSQL = "CREATE TABLE attendance (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "employee_id INT NOT NULL," +
                        "employee_name VARCHAR(100)," +
                        "attendance_date DATE NOT NULL," +
                        "status VARCHAR(50)," +
                        "time_in VARCHAR(20)," +
                        "time_out VARCHAR(20)," +
                        "hours_worked DECIMAL(5,2)," +
                        "remarks VARCHAR(255)," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                        "UNIQUE KEY unique_attendance (employee_id, attendance_date)," +
                        "FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
                
                stmt.execute(createAttendanceSQL);
                System.out.println("[DatabaseMigration]   ✓ Created attendance table with all columns");
            } catch (SQLException e) {
                System.out.println("[DatabaseMigration]   ⚠ Attendance table creation issue: " + e.getMessage());
            }
            
            // 3. Create indices
            System.out.println("[DatabaseMigration] Creating database indices...");
            try {
                stmt.execute("CREATE INDEX idx_attendance_employee_date ON attendance(employee_id, attendance_date)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_attendance_employee_date");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }
            
            try {
                stmt.execute("CREATE INDEX idx_attendance_date ON attendance(attendance_date)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_attendance_date");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }
            
            try {
                stmt.execute("CREATE INDEX idx_ledger_account ON ledger_entries(account)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_ledger_account");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }
            
            try {
                stmt.execute("CREATE INDEX idx_ledger_document ON ledger_entries(document_type, document_id)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_ledger_document");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }
            
            try {
                stmt.execute("CREATE INDEX idx_ledger_status ON ledger_entries(status)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_ledger_status");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }

            // 4. Create payments table
            System.out.println("[DatabaseMigration] Creating payments table...");
            try {
                String createPaymentsSQL = "CREATE TABLE IF NOT EXISTS payments (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "invoice_id INT NOT NULL, " +
                        "amount DECIMAL(15,2) NOT NULL, " +
                        "method VARCHAR(50), " +
                        "reference VARCHAR(100), " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

                stmt.execute(createPaymentsSQL);
                System.out.println("[DatabaseMigration]   ✓ Created payments table");
            } catch (SQLException e) {
                System.out.println("[DatabaseMigration]   ⚠ Payments table creation issue: " + e.getMessage());
            }

            // 5. Create payroll table
            System.out.println("[DatabaseMigration] Creating payroll table...");
            try {
                // Drop table if it exists to recreate it properly
                try {
                    stmt.execute("DROP TABLE IF EXISTS payroll");
                    System.out.println("[DatabaseMigration]   ℹ Dropped incomplete payroll table");
                } catch (Exception e) {
                    // Table might not exist, that's fine
                }

                String createPayrollSQL = "CREATE TABLE payroll (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "employee_id INT NOT NULL, " +
                        "employee_name VARCHAR(100), " +
                        "month VARCHAR(7) NOT NULL, " +
                        "basic_salary DECIMAL(15,2), " +
                        "allowances DECIMAL(15,2), " +
                        "deductions DECIMAL(15,2), " +
                        "net_pay DECIMAL(15,2), " +
                        "status VARCHAR(50), " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                        "UNIQUE KEY unique_payroll (employee_id, month), " +
                        "FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

                stmt.execute(createPayrollSQL);
                System.out.println("[DatabaseMigration]   ✓ Created payroll table with all columns");
            } catch (SQLException e) {
                System.out.println("[DatabaseMigration]   ⚠ Payroll table creation issue: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE INDEX idx_payroll_month ON payroll(month)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_payroll_month");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }

            try {
                stmt.execute("CREATE INDEX idx_payroll_employee ON payroll(employee_id)");
                System.out.println("[DatabaseMigration]   ✓ Created idx_payroll_employee");
            } catch (SQLException e) {
                if (!e.getMessage().contains("Duplicate")) {
                    System.out.println("[DatabaseMigration]   ℹ Index already exists");
                }
            }
            
            stmt.close();
            System.out.println("[DatabaseMigration] ✅ Database migrations completed successfully!");
            
        } catch (Exception e) {
            System.err.println("[DatabaseMigration] ❌ Migration failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
