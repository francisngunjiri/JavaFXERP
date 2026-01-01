-- ============================================================
-- Database Migration Script for ERP System
-- Purpose: Expand database schema with missing tables and columns
-- ============================================================

-- 1. Expand ledger_entries table with missing columns
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS entry_number VARCHAR(50) UNIQUE;
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS reference_document VARCHAR(100);
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS document_type VARCHAR(50);
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS document_id INT;
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'posted';
ALTER TABLE ledger_entries ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 2. Create attendance table (completely missing)
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    employee_name VARCHAR(100),
    attendance_date DATE NOT NULL,
    status VARCHAR(50),
    time_in VARCHAR(20),
    time_out VARCHAR(20),
    hours_worked DECIMAL(5,2),
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_attendance (employee_id, attendance_date),
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Create indices for better query performance
CREATE INDEX IF NOT EXISTS idx_attendance_employee_date ON attendance(employee_id, attendance_date);
CREATE INDEX IF NOT EXISTS idx_attendance_date ON attendance(attendance_date);
CREATE INDEX IF NOT EXISTS idx_ledger_account ON ledger_entries(account);
CREATE INDEX IF NOT EXISTS idx_ledger_document ON ledger_entries(document_type, document_id);
CREATE INDEX IF NOT EXISTS idx_ledger_status ON ledger_entries(status);

-- 4. Verify all tables exist
SHOW TABLES;

-- 5. Verify ledger_entries columns
DESCRIBE ledger_entries;

-- 6. Verify attendance columns
DESCRIBE attendance;
