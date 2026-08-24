package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "bills")
public class Bill {

    public static final String DRAFT = "DRAFT";
    public static final String ISSUED = "ISSUED";
    public static final String APPROVED = "APPROVED";
    public static final String PARTIAL_PAID = "PARTIAL_PAID";
    public static final String PAID = "PAID";
    public static final String RECONCILED = "RECONCILED";

    @Id
    private Long id;

    @Column(name = "bill_no", nullable = false, unique = true)
    private String billNo;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String status;

    @Column(name = "owner_signed", nullable = false)
    private boolean ownerSigned;

    @Column(name = "owner_signed_at")
    private Instant ownerSignedAt;

    @Column(name = "owner_signed_by")
    private String ownerSignedBy;

    @Column(name = "bank_account_id")
    private Long bankAccountId;

    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "customer_approved_at")
    private Instant customerApprovedAt;

    public Bill() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isOwnerSigned() {
        return ownerSigned;
    }

    public void setOwnerSigned(boolean ownerSigned) {
        this.ownerSigned = ownerSigned;
    }

    public Instant getOwnerSignedAt() {
        return ownerSignedAt;
    }

    public void setOwnerSignedAt(Instant ownerSignedAt) {
        this.ownerSignedAt = ownerSignedAt;
    }

    public String getOwnerSignedBy() {
        return ownerSignedBy;
    }

    public void setOwnerSignedBy(String ownerSignedBy) {
        this.ownerSignedBy = ownerSignedBy;
    }

    public Long getBankAccountId() {
        return bankAccountId;
    }

    public void setBankAccountId(Long bankAccountId) {
        this.bankAccountId = bankAccountId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Instant getCustomerApprovedAt() {
        return customerApprovedAt;
    }

    public void setCustomerApprovedAt(Instant customerApprovedAt) {
        this.customerApprovedAt = customerApprovedAt;
    }
}
