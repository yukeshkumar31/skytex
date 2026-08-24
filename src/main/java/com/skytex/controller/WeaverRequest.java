package com.skytex.controller;

import java.math.BigDecimal;

public class WeaverRequest {

    private String name;
    private String phone;
    private String defaultShift;
    private BigDecimal shiftWage;
    private Boolean active;
    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDefaultShift() {
        return defaultShift;
    }

    public void setDefaultShift(String defaultShift) {
        this.defaultShift = defaultShift;
    }

    public BigDecimal getShiftWage() {
        return shiftWage;
    }

    public void setShiftWage(BigDecimal shiftWage) {
        this.shiftWage = shiftWage;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
