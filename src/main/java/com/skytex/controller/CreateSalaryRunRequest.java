package com.skytex.controller;

import java.time.LocalDate;

public class CreateSalaryRunRequest {

    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String payPeriodType;
    private String notes;

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public String getPayPeriodType() {
        return payPeriodType;
    }

    public void setPayPeriodType(String payPeriodType) {
        this.payPeriodType = payPeriodType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
