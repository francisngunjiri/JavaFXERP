-- ERP System Database Schema for KSH Currency

CREATE DATABASE IF NOT EXISTS erp_system;
USE erp_system;

-- Customers Table
CREATE TABLE IF NOT EXISTS customers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(20),
    address TEXT,
    gstin_number VARCHAR(50),
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Suppliers Table
CREATE TABLE IF NOT EXISTS suppliers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(20),
    address TEXT,
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Products Table
CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(100),
    price DECIMAL(12, 2) NOT NULL,
    current_stock INT DEFAULT 0,
    min_stock INT DEFAULT 0,
    max_stock INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'in-stock',
    supplier_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL,
    INDEX idx_sku (sku),
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Invoices Table
CREATE TABLE IF NOT EXISTS invoices (
    id INT PRIMARY KEY AUTO_INCREMENT,
    invoice_number VARCHAR(50) UNIQUE NOT NULL,
    customer_id INT,
    customer_name VARCHAR(255),
    invoice_date TIMESTAMP NOT NULL,
    due_date TIMESTAMP,
    subtotal DECIMAL(12, 2) DEFAULT 0,
    tax_amount DECIMAL(12, 2) DEFAULT 0,
    total DECIMAL(12, 2) DEFAULT 0,
    status VARCHAR(20) DEFAULT 'draft',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    INDEX idx_invoice_number (invoice_number),
    INDEX idx_status (status),
    INDEX idx_invoice_date (invoice_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Invoice Items Table
CREATE TABLE IF NOT EXISTS invoice_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    invoice_id INT NOT NULL,
    description VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    rate DECIMAL(12, 2) NOT NULL,
    tax_rate DECIMAL(5, 2) DEFAULT 0,
    amount DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE,
    INDEX idx_invoice_id (invoice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ledger Entries Table
CREATE TABLE IF NOT EXISTS ledger_entries (
    id INT PRIMARY KEY AUTO_INCREMENT,
    entry_date TIMESTAMP NOT NULL,
    account VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    debit_amount DECIMAL(12, 2) DEFAULT 0,
    credit_amount DECIMAL(12, 2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_account (account),
    INDEX idx_entry_date (entry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Employees Table
CREATE TABLE IF NOT EXISTS employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(20),
    designation VARCHAR(100),
    salary DECIMAL(12, 2),
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Payroll Table
CREATE TABLE IF NOT EXISTS payroll (
    id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    month VARCHAR(7),
    salary DECIMAL(12, 2),
    deductions DECIMAL(12, 2) DEFAULT 0,
    bonus DECIMAL(12, 2) DEFAULT 0,
    net_pay DECIMAL(12, 2),
    status VARCHAR(20) DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    INDEX idx_month (month),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample Data
INSERT INTO customers (name, email, phone, address, status) VALUES
('Tech Solutions Ltd', 'contact@techsol.com', '+254 712 345 678', 'Nairobi, Kenya', 'active'),
('Global Industries', 'info@global.ke', '+254 713 456 789', 'Mombasa, Kenya', 'active'),
('Metro Systems', 'support@metro.com', '+254 714 567 890', 'Kisumu, Kenya', 'active');

INSERT INTO suppliers (name, contact_person, email, phone, status) VALUES
('Tech Supplies Co.', 'John Doe', 'john@techsupplies.com', '+254 715 678 901', 'active'),
('Cable World', 'Jane Smith', 'jane@cableworld.com', '+254 716 789 012', 'active'),
('Desk Solutions', 'Mike Johnson', 'mike@desksolutions.com', '+254 717 890 123', 'active');

INSERT INTO products (name, sku, category, price, current_stock, min_stock, max_stock, supplier_id, status) VALUES
('Wireless Headphones', 'WH-001', 'Electronics', 2500, 45, 20, 100, 1, 'in-stock'),
('USB Cable', 'UC-002', 'Accessories', 150, 15, 20, 200, 2, 'low-stock'),
('Laptop Stand', 'LS-003', 'Accessories', 800, 0, 10, 50, 3, 'out-of-stock'),
('Bluetooth Speaker', 'BS-004', 'Electronics', 3200, 78, 25, 150, 1, 'in-stock');

INSERT INTO employees (name, email, phone, designation, salary, status) VALUES
('Alice Johnson', 'alice@erp.com', '+254 720 111 222', 'Sales Manager', 45000, 'active'),
('Bob Smith', 'bob@erp.com', '+254 721 222 333', 'Accountant', 40000, 'active'),
('Carol White', 'carol@erp.com', '+254 722 333 444', 'Inventory Manager', 38000, 'active'),
('David Brown', 'david@erp.com', '+254 723 444 555', 'HR Officer', 35000, 'active');

-- Create indexes for better performance
CREATE INDEX idx_invoice_customer ON invoices(customer_id);
CREATE INDEX idx_product_supplier ON products(supplier_id);
CREATE INDEX idx_ledger_account_date ON ledger_entries(account, entry_date);
