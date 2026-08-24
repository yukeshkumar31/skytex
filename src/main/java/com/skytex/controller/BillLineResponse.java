package com.skytex.controller;

import java.math.BigDecimal;

public class BillLineResponse {

    private Long id;
    private Long paavuId;
    private String paavuCode;
    private String designNumber;
    private String clothImageUrl;
    private BigDecimal orderedMeters;
    private BigDecimal producedMeters;
    private BigDecimal deliveredMeters;
    private BigDecimal cutMeters;
    private BigDecimal billableMeters;
    private BigDecimal approvedMeters;
    private BigDecimal ratePerMeter;
    private BigDecimal cutCost;
    private BigDecimal lineAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPaavuId() {
        return paavuId;
    }

    public void setPaavuId(Long paavuId) {
        this.paavuId = paavuId;
    }

    public String getPaavuCode() {
        return paavuCode;
    }

    public void setPaavuCode(String paavuCode) {
        this.paavuCode = paavuCode;
    }

    public String getDesignNumber() {
        return designNumber;
    }

    public void setDesignNumber(String designNumber) {
        this.designNumber = designNumber;
    }

    public String getClothImageUrl() {
        return clothImageUrl;
    }

    public void setClothImageUrl(String clothImageUrl) {
        this.clothImageUrl = clothImageUrl;
    }

    public BigDecimal getOrderedMeters() {
        return orderedMeters;
    }

    public void setOrderedMeters(BigDecimal orderedMeters) {
        this.orderedMeters = orderedMeters;
    }

    public BigDecimal getProducedMeters() {
        return producedMeters;
    }

    public void setProducedMeters(BigDecimal producedMeters) {
        this.producedMeters = producedMeters;
    }

    public BigDecimal getDeliveredMeters() {
        return deliveredMeters;
    }

    public void setDeliveredMeters(BigDecimal deliveredMeters) {
        this.deliveredMeters = deliveredMeters;
    }

    public BigDecimal getCutMeters() {
        return cutMeters;
    }

    public void setCutMeters(BigDecimal cutMeters) {
        this.cutMeters = cutMeters;
    }

    public BigDecimal getBillableMeters() {
        return billableMeters;
    }

    public void setBillableMeters(BigDecimal billableMeters) {
        this.billableMeters = billableMeters;
    }

    public BigDecimal getApprovedMeters() {
        return approvedMeters;
    }

    public void setApprovedMeters(BigDecimal approvedMeters) {
        this.approvedMeters = approvedMeters;
    }

    public BigDecimal getRatePerMeter() {
        return ratePerMeter;
    }

    public void setRatePerMeter(BigDecimal ratePerMeter) {
        this.ratePerMeter = ratePerMeter;
    }

    public BigDecimal getCutCost() {
        return cutCost;
    }

    public void setCutCost(BigDecimal cutCost) {
        this.cutCost = cutCost;
    }

    public BigDecimal getLineAmount() {
        return lineAmount;
    }

    public void setLineAmount(BigDecimal lineAmount) {
        this.lineAmount = lineAmount;
    }
}
