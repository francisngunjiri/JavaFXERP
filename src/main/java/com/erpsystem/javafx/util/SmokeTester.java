package com.erpsystem.javafx.util;

import com.erpsystem.javafx.dao.InvoiceDAO;
import com.erpsystem.javafx.dao.PaymentDAO;
import com.erpsystem.javafx.dao.PayrollDAO;
import com.erpsystem.javafx.model.Invoice;
import com.erpsystem.javafx.model.Payment;
import com.erpsystem.javafx.model.Payroll;

import java.time.LocalDateTime;
import java.time.YearMonth;

public class SmokeTester {
    public static void main(String[] args) {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("DB_PORT", "3306"));
        String db = System.getenv().getOrDefault("DB_NAME", "erp_system");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String pass = System.getenv().getOrDefault("DB_PASSWORD", "");

        try {
            DatabaseConnectionPool.getInstance().initialize(host, port, db, user, pass);

            // Run migrations before testing
            System.out.println("[SmokeTester] Running database migrations...");
            DatabaseMigration.runMigrations();
            System.out.println("[SmokeTester] Migrations complete.\n");

            InvoiceDAO invoiceDAO = new InvoiceDAO();
            PaymentDAO paymentDAO = new PaymentDAO();
            PayrollDAO payrollDAO = new PayrollDAO();

            // Test Invoice Persistence
            Invoice invoice = new Invoice("SMOKE-" + System.currentTimeMillis(), 1, "Smoke Test Corp");
            invoice.addItem(new Invoice.InvoiceItem("Test Service", 1, 1000.0, 16.0));
            invoice.recalculate();
            invoice.setCreatedAt(LocalDateTime.now());
            invoice.setUpdatedAt(LocalDateTime.now());

            invoiceDAO.save(invoice);
            System.out.println("[SmokeTester] Invoice saved: " + invoice.getInvoiceNumber() + " (id=" + invoice.getId() + ")");

            // Test Payment Persistence
            Payment payment = new Payment();
            payment.setInvoiceId(invoice.getId());
            payment.setAmount(invoice.getTotal());
            payment.setMethod("Cash");
            payment.setReference("smoke-test");
            payment.setCreatedAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());

            paymentDAO.save(payment);
            System.out.println("[SmokeTester] Payment saved: amount=" + payment.getAmount() + " (id=" + payment.getId() + ")");

            System.out.println("[SmokeTester] Payments for invoice id " + invoice.getId() + ":");
            paymentDAO.findByInvoiceId(invoice.getId()).forEach(p -> {
                System.out.println("  - id=" + p.getId() + " amount=" + p.getAmount() + " method=" + p.getMethod() + " ref=" + p.getReference());
            });

            // Test Payroll Persistence
            System.out.println("\n[SmokeTester] Testing Payroll Persistence...");
            Payroll payroll = new Payroll();
            payroll.setEmployeeId(1);
            payroll.setEmployeeName("Smoke Test Employee");
            payroll.setMonth(YearMonth.now());
            payroll.setBasicSalary(50000.0);
            payroll.setAllowances(5000.0);
            payroll.setDeductions(8000.0);
            payroll.calculateNetPay();
            payroll.setStatus("Processed");
            payroll.setCreatedAt(LocalDateTime.now());
            payroll.setUpdatedAt(LocalDateTime.now());

            payrollDAO.save(payroll);
            System.out.println("[SmokeTester] Payroll saved: employee=" + payroll.getEmployeeName() + " month=" + payroll.getMonth() + " (id=" + payroll.getId() + ") netPay=" + payroll.getNetPay());

            // Verify payroll retrieval
            System.out.println("[SmokeTester] Payroll records for month " + YearMonth.now() + ":");
            payrollDAO.findByMonth(YearMonth.now().toString()).forEach(p -> {
                System.out.println("  - id=" + p.getId() + " employee=" + p.getEmployeeName() + " basic=" + p.getBasicSalary() + " net=" + p.getNetPay() + " status=" + p.getStatus());
            });

        } catch (Exception e) {
            System.err.println("[SmokeTester] Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { DatabaseConnectionPool.getInstance().close(); } catch (Exception ignored) {}
        }
    }
}
