package com.erpsystem.javafx.model;

import java.time.LocalDateTime;

public class LedgerEntry {
    private int id;
    private String entryNumber;
    private LocalDateTime entryDate;
    private String account;
    private String description;
    private String debit;
    private String credit;
    private double debitAmount;
    private double creditAmount;
    private String referenceDocument;
    private String documentType;
    private int documentId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LedgerEntry() {
        this.status = "posted";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public LedgerEntry(String account, String description, double debitAmount, double creditAmount, String referenceDocument) {
        this();
        this.account = account;
        this.description = description;
        this.debitAmount = debitAmount;
        this.creditAmount = creditAmount;
        this.referenceDocument = referenceDocument;
        this.entryNumber = "LE-" + System.currentTimeMillis();
        this.entryDate = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEntryNumber() { return entryNumber; }
    public void setEntryNumber(String entryNumber) { this.entryNumber = entryNumber; }

    public LocalDateTime getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDateTime entryDate) { this.entryDate = entryDate; }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDebit() { return debit; }
    public void setDebit(String debit) { this.debit = debit; }

    public String getCredit() { return credit; }
    public void setCredit(String credit) { this.credit = credit; }

    public double getDebitAmount() { return debitAmount; }
    public void setDebitAmount(double debitAmount) { this.debitAmount = debitAmount; }

    public double getCreditAmount() { return creditAmount; }
    public void setCreditAmount(double creditAmount) { this.creditAmount = creditAmount; }

    public String getReferenceDocument() { return referenceDocument; }
    public void setReferenceDocument(String referenceDocument) { this.referenceDocument = referenceDocument; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public int getDocumentId() { return documentId; }
    public void setDocumentId(int documentId) { this.documentId = documentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
