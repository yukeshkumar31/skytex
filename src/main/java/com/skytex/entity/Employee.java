package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "employees")
public class Employee {

    public static final String WEAVER = "WEAVER";
    public static final String ALTERNATE_WEAVER = "ALTERNATE_WEAVER";
    public static final String SUPERVISOR = "SUPERVISOR";
    public static final String MANAGER = "MANAGER";
    public static final String ELECTRICIAN = "ELECTRICIAN";

    public static final String PERMANENT = "PERMANENT";
    public static final String TEMPORARY = "TEMPORARY";

    public static final String DAY = "DAY";
    public static final String NIGHT = "NIGHT";

    public static final List<String> ROLES = List.of(
            WEAVER, ALTERNATE_WEAVER, SUPERVISOR, MANAGER, ELECTRICIAN);
    public static final List<String> EMPLOYMENT_TYPES = List.of(PERMANENT, TEMPORARY);
    public static final List<String> SHIFTS = List.of(DAY, NIGHT);

    public static final String DAILY = "DAILY";
    public static final String WEEKLY = "WEEKLY";
    public static final String MONTHLY = "MONTHLY";

    public static final List<String> PAY_FREQUENCIES = List.of(DAILY, WEEKLY, MONTHLY);

    @Id
    private Long id;

    @Column(name = "employee_code", nullable = false, unique = true)
    private String employeeCode;

    @Column(nullable = false)
    private String name;

    private String phone;

    @Column(nullable = false)
    private String role;

    @Column(name = "employment_type", nullable = false)
    private String employmentType;

    @Column(name = "default_shift")
    private String defaultShift;

    @Column(name = "pay_frequency", nullable = false)
    private String payFrequency;

    @Column(name = "wage_rate", nullable = false)
    private BigDecimal wageRate;

    @Column(nullable = false)
    private boolean active;

    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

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

    public String getPayFrequency() {
        return payFrequency;
    }

    public void setPayFrequency(String payFrequency) {
        this.payFrequency = payFrequency;
    }

    public BigDecimal getWageRate() {
        return wageRate;
    }

    public void setWageRate(BigDecimal wageRate) {
        this.wageRate = wageRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
