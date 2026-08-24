package com.skytex.controller;

import java.math.BigDecimal;

public class EmployeeRequest {

    private String name;
    private String phone;
    private String role;
    private String employmentType;
    private String defaultShift;
    private BigDecimal weeklyWage;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getDefaultShift() {
        return defaultShift;
    }

    public void setDefaultShift(String defaultShift) {
        this.defaultShift = defaultShift;
    }

    public BigDecimal getWeeklyWage() {
        return weeklyWage;
    }

    public void setWeeklyWage(BigDecimal weeklyWage) {
        this.weeklyWage = weeklyWage;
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
