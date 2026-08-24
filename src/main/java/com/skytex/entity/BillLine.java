package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "bill_lines")
public class BillLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bill_id", nullable = false)
    private Long billId;

    @Column(name = "paavu_id", nullable = false)
    private Long paavuId;

    @Column(name = "paavu_code", nullable = false)
    private String paavuCode;

    @Column(name = "design_number", nullable = false)
    private String designNumber;

    @Column(name = "cloth_image_url")
    private String clothImageUrl;

    @Column(name = "ordered_meters", nullable = false)
    private BigDecimal orderedMeters;

    @Column(name = "produced_meters", nullable = false)
    private BigDecimal producedMeters;

    @Column(name = "delivered_meters", nullable = false)
    private BigDecimal deliveredMeters;

    @Column(name = "cut_meters", nullable = false)
    private BigDecimal cutMeters;

    @Column(name = "billable_meters", nullable = false)
    private BigDecimal billableMeters;

    @Column(name = "approved_meters")
    private BigDecimal approvedMeters;

    @Column(name = "rate_per_meter", nullable = false)
    private BigDecimal ratePerMeter;

    @Column(name = "cut_cost", nullable = false)
    private BigDecimal cutCost;

    @Column(name = "line_amount", nullable = false)
    private BigDecimal lineAmount;

    public BillLine() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBillId() {
        return billId;
    }

    public void setBillId(Long billId) {
        this.billId = billId;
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
