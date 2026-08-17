package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "yarn_receipts")
public class YarnReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paavu_id", nullable = false)
    private Long paavuId;

    @Column(name = "received_on", nullable = false)
    private LocalDate receivedOn;

    @Column(name = "kg_received", nullable = false)
    private BigDecimal kgReceived;

    @Column(name = "extra_kg", nullable = false)
    private BigDecimal extraKg;

    @Column(length = 500)
    private String notes;

    public YarnReceipt() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPaavuId() {
        return paavuId;
    }

    public void setPaavuId(Long paavuId) {
        this.paavuId = paavuId;
    }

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
