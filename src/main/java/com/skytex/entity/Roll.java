package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "rolls")
public class Roll {

    @Id
    @Column(name = "roll_id")
    private String rollId;

    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "paavu_id")
    private Long paavuId;

    @Column(name = "meters")
    private BigDecimal meters;

    @Column(name = "status")
    private String status;

    @Column(name = "loom_number")
    private String loomNumber;

    @Column(name = "design_number")
    private String designNumber;

    @Column(name = "weft_design_number")
    private String weftDesignNumber;

    @Column(name = "dobby_design_number")
    private String dobbyDesignNumber;

    @Column(name = "cloth_image_url")
    private String clothImageUrl;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "first_piece", nullable = false)
    private boolean firstPiece;

    public Roll() {
    }

    public String getRollId() {
        return rollId;
    }

    public void setRollId(String rollId) {
        this.rollId = rollId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getPaavuId() {
        return paavuId;
    }

    public void setPaavuId(Long paavuId) {
        this.paavuId = paavuId;
    }

    public BigDecimal getMeters() {
        return meters;
    }

    public void setMeters(BigDecimal meters) {
        this.meters = meters;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLoomNumber() {
        return loomNumber;
    }

    public void setLoomNumber(String loomNumber) {
        this.loomNumber = loomNumber;
    }

    public String getDesignNumber() {
        return designNumber;
    }

    public void setDesignNumber(String designNumber) {
        this.designNumber = designNumber;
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

    public boolean isFirstPiece() {
        return firstPiece;
    }

    public void setFirstPiece(boolean firstPiece) {
        this.firstPiece = firstPiece;
    }
}
