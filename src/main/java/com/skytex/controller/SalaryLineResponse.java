package com.skytex.controller;

import java.math.BigDecimal;

public class SalaryLineResponse {

    private Long id;
    private Long weaverId;
    private String weaverCode;
    private String weaverName;
    private int shiftsPresent;
    private int shiftsHalf;
    private int shiftsAbsent;
    private BigDecimal shiftWage;
    private BigDecimal grossAmount;
    private BigDecimal deductions;
    private BigDecimal netAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWeaverId() {
        return weaverId;
    }

    public void setWeaverId(Long weaverId) {
        this.weaverId = weaverId;
    }

    public String getWeaverCode() {
        return weaverCode;
    }

    public void setWeaverCode(String weaverCode) {
        this.weaverCode = weaverCode;
    }

    public String getWeaverName() {
        return weaverName;
    }

    public void setWeaverName(String weaverName) {
        this.weaverName = weaverName;
    }

    public int getShiftsPresent() {
        return shiftsPresent;
    }

    public void setShiftsPresent(int shiftsPresent) {
        this.shiftsPresent = shiftsPresent;
    }

    public int getShiftsHalf() {
        return shiftsHalf;
    }

    public void setShiftsHalf(int shiftsHalf) {
        this.shiftsHalf = shiftsHalf;
    }

    public int getShiftsAbsent() {
        return shiftsAbsent;
    }

    public void setShiftsAbsent(int shiftsAbsent) {
        this.shiftsAbsent = shiftsAbsent;
    }

    public BigDecimal getShiftWage() {
        return shiftWage;
    }

    public void setShiftWage(BigDecimal shiftWage) {
        this.shiftWage = shiftWage;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }
}
