package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "salary_lines", uniqueConstraints = @UniqueConstraint(columnNames = {
        "salary_run_id", "weaver_id"}))
public class SalaryLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "salary_run_id", nullable = false)
    private Long salaryRunId;

    @Column(name = "weaver_id", nullable = false)
    private Long weaverId;

    @Column(name = "weaver_code", nullable = false)
    private String weaverCode;

    @Column(name = "weaver_name", nullable = false)
    private String weaverName;

    @Column(name = "shifts_present", nullable = false)
    private int shiftsPresent;

    @Column(name = "shifts_half", nullable = false)
    private int shiftsHalf;

    @Column(name = "shifts_absent", nullable = false)
    private int shiftsAbsent;

    @Column(name = "shift_wage", nullable = false)
    private BigDecimal shiftWage;

    @Column(name = "gross_amount", nullable = false)
    private BigDecimal grossAmount;

    @Column(nullable = false)
    private BigDecimal deductions;

    @Column(name = "net_amount", nullable = false)
    private BigDecimal netAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSalaryRunId() {
        return salaryRunId;
    }

    public void setSalaryRunId(Long salaryRunId) {
        this.salaryRunId = salaryRunId;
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
