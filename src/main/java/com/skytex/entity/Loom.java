package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "looms")
public class Loom {

    @Id
    @Column(name = "loom_number")
    private String loomNumber;

    @Column(nullable = false)
    private String name;

    @Column(name = "current_paavu_id")
    private Long currentPaavuId;

    public Loom() {
    }

    public String getLoomNumber() {
        return loomNumber;
    }

    public void setLoomNumber(String loomNumber) {
        this.loomNumber = loomNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCurrentPaavuId() {
        return currentPaavuId;
    }

    public void setCurrentPaavuId(Long currentPaavuId) {
        this.currentPaavuId = currentPaavuId;
    }
}
