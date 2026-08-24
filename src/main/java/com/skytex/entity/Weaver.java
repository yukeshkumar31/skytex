package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "weavers")
public class Weaver {

    public static final String DAY = "DAY";
    public static final String NIGHT = "NIGHT";
    public static final List<String> SHIFTS = List.of(DAY, NIGHT);

    @Id
    private Long id;

    @Column(name = "weaver_code", nullable = false, unique = true)
    private String weaverCode;

    @Column(nullable = false)
    private String name;

    private String phone;

    @Column(name = "default_shift", nullable = false)
    private String defaultShift;

    @Column(name = "shift_wage", nullable = false)
    private BigDecimal shiftWage;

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

    public String getWeaverCode() {
        return weaverCode;
    }

    public void setWeaverCode(String weaverCode) {
        this.weaverCode = weaverCode;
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
