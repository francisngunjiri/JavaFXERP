package com.erpsystem.javafx.model;

import java.time.LocalDateTime;
import java.time.YearMonth;

public class Payroll {
    private int id;
    private int employeeId;
    private String employeeName;
    private YearMonth month;
    private double basicSalary;
    private double allowances;
    private double deductions;
    private double netPay;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Payroll() {}

    public Payroll(int employeeId, String employeeName, YearMonth month) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.month = month;
        this.status = "draft";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public YearMonth getMonth() { return month; }
    public void setMonth(YearMonth month) { this.month = month; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public double getAllowances() { return allowances; }
    public void setAllowances(double allowances) { this.allowances = allowances; }

    public double getDeductions() { return deductions; }
    public void setDeductions(double deductions) { this.deductions = deductions; }

    public double getNetPay() { return netPay; }
    public void setNetPay(double netPay) { this.netPay = netPay; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void calculateNetPay() {
        this.netPay = basicSalary + allowances - deductions;
    }
}
