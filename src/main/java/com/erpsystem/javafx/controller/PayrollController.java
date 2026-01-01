package com.erpsystem.javafx.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import com.erpsystem.javafx.dao.PayrollDAO;
import com.erpsystem.javafx.dao.EmployeeDAO;
import com.erpsystem.javafx.model.Payroll;
import com.erpsystem.javafx.model.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class PayrollController {
    private static final Logger logger = LoggerFactory.getLogger(PayrollController.class);
    private PayrollDAO payrollDAO;
    private EmployeeDAO employeeDAO;

    @FXML private TabPane payrollTabPane;
    
    // Salary Structure Tab
    @FXML private TableView<EmployeeSalary> salaryTableView;
    @FXML private TextField employeeSearchField;
    @FXML private ComboBox<String> departmentFilter;
    
    // Payroll Processing Tab
    @FXML private ComboBox<String> monthSelector;
    @FXML private Label totalPayrollLabel;
    @FXML private TableView<PayrollRecord> payrollTableView;
    @FXML private Button processPayrollButton;
    
    // Statutory Reports Tab
    @FXML private TableView<StatutoryReport> statutoryReportsTableView;
    @FXML private Button generateITRButton;
    @FXML private Button generatePFReportButton;
    
    // Employee Attendance Tab
    @FXML private TableView<AttendanceRecord> attendanceTableView;
    @FXML private DatePicker attendanceDatePicker;

    public PayrollController() {
        this.payrollDAO = new PayrollDAO();
        this.employeeDAO = new EmployeeDAO();
    }

    @FXML
    public void initialize() {
        setupSalaryStructureTab();
        setupPayrollProcessingTab();
        setupStatutoryReportsTab();
        setupAttendanceTab();
    }

    private void setupSalaryStructureTab() {
        // Mock employee salary data
        ObservableList<EmployeeSalary> salaries = FXCollections.observableArrayList(
            new EmployeeSalary(1, "John Kimani", "IT", 85000, 5000, 2500, 82500),
            new EmployeeSalary(2, "Sarah Kipchoge", "HR", 65000, 4000, 1500, 63500),
            new EmployeeSalary(3, "Peter Kiplagat", "Finance", 95000, 6000, 3000, 92000),
            new EmployeeSalary(4, "Grace Mutua", "Operations", 55000, 3500, 1000, 54500),
            new EmployeeSalary(5, "James Ochieng", "IT", 75000, 4500, 2000, 73500)
        );

        TableColumn<EmployeeSalary, Integer> idCol = new TableColumn<>("Employee ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getId()
        ));

        TableColumn<EmployeeSalary, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getName()
        ));

        TableColumn<EmployeeSalary, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDepartment()
        ));

        TableColumn<EmployeeSalary, Double> basicCol = new TableColumn<>("Basic Salary (KSH)");
        basicCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getBasicSalary()
        ));

        TableColumn<EmployeeSalary, Double> allowanceCol = new TableColumn<>("Allowances (KSH)");
        allowanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAllowances()
        ));

        TableColumn<EmployeeSalary, Double> deductionCol = new TableColumn<>("Deductions (KSH)");
        deductionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getDeductions()
        ));

        TableColumn<EmployeeSalary, Double> netCol = new TableColumn<>("Net Salary (KSH)");
        netCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getNetSalary()
        ));

        salaryTableView.getColumns().setAll(idCol, nameCol, deptCol, basicCol, allowanceCol, deductionCol, netCol);
        salaryTableView.setItems(salaries);

        // Setup department filter
        departmentFilter.setItems(FXCollections.observableArrayList(
            "All", "IT", "HR", "Finance", "Operations", "Marketing"
        ));
        departmentFilter.setValue("All");
    }

    private void setupPayrollProcessingTab() {
        // Month selector - populate with recent months
        monthSelector.setItems(FXCollections.observableArrayList(
            "January 2024", "February 2024", "March 2024", "April 2024", 
            "May 2024", "June 2024", "July 2024", "August 2024"
        ));
        monthSelector.setValue("August 2024");

        // Load payroll records from database for selected month
        loadPayrollForMonth("2024-08");
        
        // Add listener for month change
        monthSelector.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String monthStr = extractYearMonth(newVal);
                loadPayrollForMonth(monthStr);
            }
        });
    }

    private String extractYearMonth(String monthString) {
        // Convert "August 2024" to "2024-08"
        String[] parts = monthString.split(" ");
        int year = Integer.parseInt(parts[1]);
        String month = parts[0];
        int monthNum = java.time.Month.valueOf(month.toUpperCase()).getValue();
        return String.format("%d-%02d", year, monthNum);
    }

    private void loadPayrollForMonth(String month) {
        try {
            List<Payroll> payrolls = payrollDAO.findByMonth(month);
            ObservableList<PayrollRecord> records = FXCollections.observableArrayList();
            
            for (Payroll payroll : payrolls) {
                records.add(new PayrollRecord(
                    payroll.getEmployeeId(),
                    payroll.getEmployeeName(),
                    payroll.getBasicSalary(),
                    payroll.getAllowances(),
                    payroll.getDeductions(),
                    payroll.getNetPay(),
                    payroll.getStatus()
                ));
            }

            // Setup table columns if not already done
            if (payrollTableView.getColumns().isEmpty()) {
                setupPayrollTableColumns();
            }

            payrollTableView.setItems(records);

            // Calculate total payroll
            double totalPayroll = records.stream()
                .mapToDouble(PayrollRecord::getNetPay)
                .sum();
            totalPayrollLabel.setText(String.format("Total Payroll: KSH %.2f", totalPayroll));
            
            logger.info("Loaded {} payroll records for month {}", records.size(), month);
        } catch (Exception e) {
            logger.error("Failed to load payroll records", e);
            showAlert("Error", "Failed to load payroll records: " + e.getMessage());
        }
    }

    private void setupPayrollTableColumns() {
        TableColumn<PayrollRecord, Integer> idCol = new TableColumn<>("Emp ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getEmployeeId()
        ));

        TableColumn<PayrollRecord, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getEmployeeName()
        ));

        TableColumn<PayrollRecord, Double> basicCol = new TableColumn<>("Basic (KSH)");
        basicCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getBasicSalary()
        ));

        TableColumn<PayrollRecord, Double> allowanceCol = new TableColumn<>("Allowances (KSH)");
        allowanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getAllowances()
        ));

        TableColumn<PayrollRecord, Double> deductionCol = new TableColumn<>("Deductions (KSH)");
        deductionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getDeductions()
        ));

        TableColumn<PayrollRecord, Double> netCol = new TableColumn<>("Net Pay (KSH)");
        netCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getNetPay()
        ));

        TableColumn<PayrollRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        payrollTableView.getColumns().setAll(idCol, nameCol, basicCol, allowanceCol, deductionCol, netCol, statusCol);
    }

    private void setupStatutoryReportsTab() {
        // Mock statutory reports
        ObservableList<StatutoryReport> reports = FXCollections.observableArrayList(
            new StatutoryReport(1, "Income Tax Returns (ITR)", "Annual", "2024-06-30", "Pending"),
            new StatutoryReport(2, "Provident Fund Report (PF)", "Monthly", "2024-08-05", "Completed"),
            new StatutoryReport(3, "Health Insurance Report (ESI)", "Monthly", "2024-08-10", "Pending"),
            new StatutoryReport(4, "Labor Compliance Report", "Quarterly", "2024-09-15", "Pending"),
            new StatutoryReport(5, "Professional Tax Report", "Quarterly", "2024-08-15", "Completed")
        );

        TableColumn<StatutoryReport, Integer> idCol = new TableColumn<>("Report ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getId()
        ));

        TableColumn<StatutoryReport, String> nameCol = new TableColumn<>("Report Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getReportName()
        ));

        TableColumn<StatutoryReport, String> frequencyCol = new TableColumn<>("Frequency");
        frequencyCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getFrequency()
        ));

        TableColumn<StatutoryReport, String> deadlineCol = new TableColumn<>("Deadline");
        deadlineCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getDeadline()
        ));

        TableColumn<StatutoryReport, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        statutoryReportsTableView.getColumns().setAll(idCol, nameCol, frequencyCol, deadlineCol, statusCol);
        statutoryReportsTableView.setItems(reports);
    }

    private void setupAttendanceTab() {
        attendanceDatePicker.setValue(LocalDate.now());

        // Mock attendance data
        ObservableList<AttendanceRecord> attendance = FXCollections.observableArrayList(
            new AttendanceRecord(1, "John Kimani", LocalDate.now(), "Present", "09:00"),
            new AttendanceRecord(2, "Sarah Kipchoge", LocalDate.now(), "Present", "08:45"),
            new AttendanceRecord(3, "Peter Kiplagat", LocalDate.now(), "Late", "09:30"),
            new AttendanceRecord(4, "Grace Mutua", LocalDate.now(), "Present", "09:15"),
            new AttendanceRecord(5, "James Ochieng", LocalDate.now(), "Absent", "-")
        );

        TableColumn<AttendanceRecord, Integer> idCol = new TableColumn<>("Employee ID");
        idCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
            cellData.getValue().getEmployeeId()
        ));

        TableColumn<AttendanceRecord, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getEmployeeName()
        ));

        TableColumn<AttendanceRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getAttendanceDate().toString()
        ));

        TableColumn<AttendanceRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getStatus()
        ));

        TableColumn<AttendanceRecord, String> checkInCol = new TableColumn<>("Check-in Time");
        checkInCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
            cellData.getValue().getCheckInTime()
        ));

        attendanceTableView.getColumns().setAll(idCol, nameCol, dateCol, statusCol, checkInCol);
        attendanceTableView.setItems(attendance);
    }

    @FXML
    private void handleProcessPayroll() {
        String monthString = monthSelector.getValue();
        if (monthString == null || monthString.isEmpty()) {
            showAlert("Error", "Please select a month first");
            return;
        }

        try {
            String monthStr = extractYearMonth(monthString);
            YearMonth month = YearMonth.parse(monthStr);
            
            // Get all employees
            List<Employee> employees = employeeDAO.findAll();
            int processedCount = 0;

            for (Employee employee : employees) {
                // Check if payroll already exists for this month
                List<Payroll> existing = payrollDAO.findByMonth(monthStr);
                boolean alreadyProcessed = existing.stream()
                    .anyMatch(p -> p.getEmployeeId() == employee.getId());
                
                if (!alreadyProcessed) {
                    // Create payroll record
                    Payroll payroll = new Payroll();
                    payroll.setEmployeeId(employee.getId());
                    payroll.setEmployeeName(employee.getName());
                    payroll.setMonth(month);
                    
                    // Use employee's salary as basic salary; set allowances and deductions as percentage
                    double basicSalary = employee.getSalary();
                    double allowances = basicSalary * 0.05; // 5% allowances
                    double deductions = basicSalary * 0.08; // 8% deductions (tax, insurance, etc)
                    
                    payroll.setBasicSalary(basicSalary);
                    payroll.setAllowances(allowances);
                    payroll.setDeductions(deductions);
                    payroll.calculateNetPay();
                    payroll.setStatus("Processed");
                    
                    payrollDAO.save(payroll);
                    processedCount++;
                }
            }

            // Reload payroll table
            loadPayrollForMonth(monthStr);
            
            showAlert("Success", "Payroll processed successfully for " + processedCount + " employees");
            logger.info("Payroll processed for month: {} ({} employees)", monthStr, processedCount);
        } catch (Exception e) {
            logger.error("Failed to process payroll", e);
            showAlert("Error", "Failed to process payroll: " + e.getMessage());
        }
    }

    @FXML
    private void handleGenerateITR() {
        System.out.println("Generating Income Tax Returns...");
        showAlert("Info", "Income Tax Returns feature coming soon");
    }

    @FXML
    private void handleGeneratePFReport() {
        System.out.println("Generating Provident Fund Report...");
        showAlert("Info", "Provident Fund Report feature coming soon");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner classes for data models
    public static class EmployeeSalary {
        private int id;
        private String name;
        private String department;
        private double basicSalary;
        private double allowances;
        private double deductions;
        private double netSalary;

        public EmployeeSalary(int id, String name, String department, double basicSalary,
                             double allowances, double deductions, double netSalary) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.basicSalary = basicSalary;
            this.allowances = allowances;
            this.deductions = deductions;
            this.netSalary = netSalary;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getDepartment() { return department; }
        public double getBasicSalary() { return basicSalary; }
        public double getAllowances() { return allowances; }
        public double getDeductions() { return deductions; }
        public double getNetSalary() { return netSalary; }
    }

    public static class PayrollRecord {
        private int employeeId;
        private String employeeName;
        private double basicSalary;
        private double allowances;
        private double deductions;
        private double netPay;
        private String status;

        public PayrollRecord(int employeeId, String employeeName, double basicSalary,
                           double allowances, double deductions, double netPay, String status) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.basicSalary = basicSalary;
            this.allowances = allowances;
            this.deductions = deductions;
            this.netPay = netPay;
            this.status = status;
        }

        public int getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public double getBasicSalary() { return basicSalary; }
        public double getAllowances() { return allowances; }
        public double getDeductions() { return deductions; }
        public double getNetPay() { return netPay; }
        public String getStatus() { return status; }
    }

    public static class StatutoryReport {
        private int id;
        private String reportName;
        private String frequency;
        private String deadline;
        private String status;

        public StatutoryReport(int id, String reportName, String frequency, String deadline, String status) {
            this.id = id;
            this.reportName = reportName;
            this.frequency = frequency;
            this.deadline = deadline;
            this.status = status;
        }

        public int getId() { return id; }
        public String getReportName() { return reportName; }
        public String getFrequency() { return frequency; }
        public String getDeadline() { return deadline; }
        public String getStatus() { return status; }
    }

    public static class AttendanceRecord {
        private int employeeId;
        private String employeeName;
        private LocalDate attendanceDate;
        private String status;
        private String checkInTime;

        public AttendanceRecord(int employeeId, String employeeName, LocalDate attendanceDate,
                               String status, String checkInTime) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.attendanceDate = attendanceDate;
            this.status = status;
            this.checkInTime = checkInTime;
        }

        public int getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public LocalDate getAttendanceDate() { return attendanceDate; }
        public String getStatus() { return status; }
        public String getCheckInTime() { return checkInTime; }
    }
}
