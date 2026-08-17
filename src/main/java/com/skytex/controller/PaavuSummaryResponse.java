package com.skytex.controller;

import java.math.BigDecimal;
import java.time.Instant;

public class PaavuSummaryResponse {

    private Long id;
    private String paavuCode;
    private Long customerId;
    private String customerName;
    private String weftDesignNumber;
    private String dobbyDesignNumber;
    private String clothImageUrl;
    private String weftImageUrl;
    private String dobbyImageUrl;
    private BigDecimal orderMeters;
    private BigDecimal requiredWovenMeters;
    private BigDecimal wovenMeters;
    private BigDecimal requiredYarnKg;
    private BigDecimal receivedYarnKg;
    private BigDecimal extraYarnKg;
    private String status;
    private Instant createdAt;
    private String loadedLoomNumber;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPaavuCode() {
        return paavuCode;
    }

    public void setPaavuCode(String paavuCode) {
        this.paavuCode = paavuCode;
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

    public String getWeftDesignNumber() {
        return weftDesignNumber;
    }

    public void setWeftDesignNumber(String weftDesignNumber) {
        this.weftDesignNumber = weftDesignNumber;
    }

    public String getDobbyDesignNumber() {
        return dobbyDesignNumber;
    }

    public void setDobbyDesignNumber(String dobbyDesignNumber) {
        this.dobbyDesignNumber = dobbyDesignNumber;
    }

    public String getClothImageUrl() {
        return clothImageUrl;
    }

    public void setClothImageUrl(String clothImageUrl) {
        this.clothImageUrl = clothImageUrl;
    }

    public String getWeftImageUrl() {
        return weftImageUrl;
    }

    public void setWeftImageUrl(String weftImageUrl) {
        this.weftImageUrl = weftImageUrl;
    }

    public String getDobbyImageUrl() {
        return dobbyImageUrl;
    }

    public void setDobbyImageUrl(String dobbyImageUrl) {
        this.dobbyImageUrl = dobbyImageUrl;
    }

    public BigDecimal getOrderMeters() {
        return orderMeters;
    }

    public void setOrderMeters(BigDecimal orderMeters) {
        this.orderMeters = orderMeters;
    }

    public BigDecimal getRequiredWovenMeters() {
        return requiredWovenMeters;
    }

    public void setRequiredWovenMeters(BigDecimal requiredWovenMeters) {
        this.requiredWovenMeters = requiredWovenMeters;
    }

    public BigDecimal getWovenMeters() {
        return wovenMeters;
    }

    public void setWovenMeters(BigDecimal wovenMeters) {
        this.wovenMeters = wovenMeters;
    }

    public BigDecimal getRequiredYarnKg() {
        return requiredYarnKg;
    }

    public void setRequiredYarnKg(BigDecimal requiredYarnKg) {
        this.requiredYarnKg = requiredYarnKg;
    }

    public BigDecimal getReceivedYarnKg() {
        return receivedYarnKg;
    }

    public void setReceivedYarnKg(BigDecimal receivedYarnKg) {
        this.receivedYarnKg = receivedYarnKg;
    }

    public BigDecimal getExtraYarnKg() {
        return extraYarnKg;
    }

    public void setExtraYarnKg(BigDecimal extraYarnKg) {
        this.extraYarnKg = extraYarnKg;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getLoadedLoomNumber() {
        return loadedLoomNumber;
    }

    public void setLoadedLoomNumber(String loadedLoomNumber) {
        this.loadedLoomNumber = loadedLoomNumber;
    }
}
