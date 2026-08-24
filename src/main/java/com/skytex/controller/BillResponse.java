package com.skytex.controller;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class BillResponse {

    private Long id;
    private String billNo;
    private Long customerId;
    private String customerName;
    private String status;
    private boolean ownerSigned;
    private Instant ownerSignedAt;
    private String ownerSignedBy;
    private Long bankAccountId;
    private String notes;
    private Instant createdAt;
    private Instant issuedAt;
    private Instant customerApprovedAt;
    private BigDecimal totalBillableMeters;
    private BigDecimal totalCutCost;
    private BigDecimal totalAmount;
    private BigDecimal paidTotal;
    private BigDecimal balanceDue;
    private List<Long> paavuIds = new ArrayList<>();
    private List<BillLineResponse> lines = new ArrayList<>();
    private List<BillPaymentResponse> payments = new ArrayList<>();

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

    public BigDecimal getTotalBillableMeters() {
        return totalBillableMeters;
    }

    public void setTotalBillableMeters(BigDecimal totalBillableMeters) {
        this.totalBillableMeters = totalBillableMeters;
    }

    public BigDecimal getTotalCutCost() {
        return totalCutCost;
    }

    public void setTotalCutCost(BigDecimal totalCutCost) {
        this.totalCutCost = totalCutCost;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getPaidTotal() {
        return paidTotal;
    }

    public void setPaidTotal(BigDecimal paidTotal) {
        this.paidTotal = paidTotal;
    }

    public BigDecimal getBalanceDue() {
        return balanceDue;
    }

    public void setBalanceDue(BigDecimal balanceDue) {
        this.balanceDue = balanceDue;
    }

    public List<Long> getPaavuIds() {
        return paavuIds;
    }

    public void setPaavuIds(List<Long> paavuIds) {
        this.paavuIds = paavuIds;
    }

    public List<BillLineResponse> getLines() {
        return lines;
    }

    public void setLines(List<BillLineResponse> lines) {
        this.lines = lines;
    }

    public List<BillPaymentResponse> getPayments() {
        return payments;
    }

    public void setPayments(List<BillPaymentResponse> payments) {
        this.payments = payments;
    }
}
