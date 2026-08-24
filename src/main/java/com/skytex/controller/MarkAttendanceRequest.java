package com.skytex.controller;

import java.time.LocalDate;

public class MarkAttendanceRequest {

    private Long weaverId;
    private LocalDate workDate;
    private String shiftType;
    private String status;
    private String loomNumber;
    private String notes;

    public Long getWeaverId() {
        return weaverId;
    }

    public void setWeaverId(Long weaverId) {
        this.weaverId = weaverId;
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
}
