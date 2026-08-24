package com.skytex.controller;

import java.math.BigDecimal;

public class CreatePaavuCutRequest {

    private String designNumber;
    private BigDecimal meters;
    private BigDecimal cutCost;
    private String reason;

    public String getDesignNumber() {
        return designNumber;
    }

    public void setDesignNumber(String designNumber) {
        this.designNumber = designNumber;
    }

    public BigDecimal getMeters() {
        return meters;
    }

    public void setMeters(BigDecimal meters) {
        this.meters = meters;
    }

    public BigDecimal getCutCost() {
        return cutCost;
    }

    public void setCutCost(BigDecimal cutCost) {
        this.cutCost = cutCost;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
