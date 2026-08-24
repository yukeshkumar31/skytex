package com.skytex.controller;

import com.skytex.entity.PaavuCut;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PaavuMetersSummaryResponse {

    private Long paavuId;
    private String paavuCode;
    private String customerName;
    private String status;
    private BigDecimal orderedMeters;
    private BigDecimal producedMeters;
    private BigDecimal deliveredMeters;
    private BigDecimal cutMeters;
    private BigDecimal billableMeters;
    private BigDecimal cutCostTotal;
    private List<PaavuCut> cuts = new ArrayList<>();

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

    public BigDecimal getCutCostTotal() {
        return cutCostTotal;
    }

    public void setCutCostTotal(BigDecimal cutCostTotal) {
        this.cutCostTotal = cutCostTotal;
    }

    public List<PaavuCut> getCuts() {
        return cuts;
    }

    public void setCuts(List<PaavuCut> cuts) {
        this.cuts = cuts;
    }
}
