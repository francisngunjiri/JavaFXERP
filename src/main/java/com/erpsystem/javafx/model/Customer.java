package com.erpsystem.javafx.model;

import java.time.LocalDateTime;

public class Customer {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String gstinNumber;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Customer() {
    }

    public Customer(String name, String email, String phone, String address, String gstinNumber) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.gstinNumber = gstinNumber;
        this.status = "active";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGstinNumber() { return gstinNumber; }
    public void setGstinNumber(String gstinNumber) { this.gstinNumber = gstinNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
