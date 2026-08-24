package com.skytex.controller;

import java.time.Instant;
import java.time.LocalDate;

public class WeaverAttendanceResponse {

    private Long id;
    private Long weaverId;
    private String weaverCode;
    private String weaverName;
    private LocalDate workDate;
    private String shiftType;
    private String status;
    private String loomNumber;
    private String notes;
    private Instant markedAt;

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

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public String getShiftType() {
        return shiftType;
    }

    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getMarkedAt() {
        return markedAt;
    }

    public void setMarkedAt(Instant markedAt) {
        this.markedAt = markedAt;
    }
}
