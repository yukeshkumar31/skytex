package com.skytex.controller;

import java.math.BigDecimal;
import java.time.Instant;

public class LoomStatusResponse {

    private String loomNumber;
    private String name;
    private Long currentPaavuId;
    private String paavuCode;
    private String status;
    private String customerName;
    private String weftDesignNumber;
    private String dobbyDesignNumber;
    private String clothImageUrl;
    private String weftImageUrl;
    private String dobbyImageUrl;
    private BigDecimal requiredWovenMeters;
    private BigDecimal wovenMeters;
    private Instant loadedAt;
    private String paavuStatus;
    private boolean firstPiecePending;
    private long rollCount;

    public String getLoomNumber() {
        return loomNumber;
    }

    public void setLoomNumber(String loomNumber) {
        this.loomNumber = loomNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCurrentPaavuId() {
        return currentPaavuId;
    }

    public void setCurrentPaavuId(Long currentPaavuId) {
        this.currentPaavuId = currentPaavuId;
    }

    public String getPaavuCode() {
        return paavuCode;
    }

    public void setPaavuCode(String paavuCode) {
        this.paavuCode = paavuCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Instant getLoadedAt() {
        return loadedAt;
    }

    public void setLoadedAt(Instant loadedAt) {
        this.loadedAt = loadedAt;
    }

    public String getPaavuStatus() {
        return paavuStatus;
    }

    public void setPaavuStatus(String paavuStatus) {
        this.paavuStatus = paavuStatus;
    }

    public boolean isFirstPiecePending() {
        return firstPiecePending;
    }

    public void setFirstPiecePending(boolean firstPiecePending) {
        this.firstPiecePending = firstPiecePending;
    }

    public long getRollCount() {
        return rollCount;
    }

    public void setRollCount(long rollCount) {
        this.rollCount = rollCount;
    }
}
