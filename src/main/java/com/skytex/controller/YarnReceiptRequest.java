package com.skytex.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

public class YarnReceiptRequest {

    private LocalDate receivedOn;
    private BigDecimal kgReceived;
    private BigDecimal extraKg;
    private String notes;

    public LocalDate getReceivedOn() {
        return receivedOn;
    }

    public void setReceivedOn(LocalDate receivedOn) {
        this.receivedOn = receivedOn;
    }

    public BigDecimal getKgReceived() {
        return kgReceived;
    }

    public void setKgReceived(BigDecimal kgReceived) {
        this.kgReceived = kgReceived;
    }

    public BigDecimal getExtraKg() {
        return extraKg;
    }

    public void setExtraKg(BigDecimal extraKg) {
        this.extraKg = extraKg;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
