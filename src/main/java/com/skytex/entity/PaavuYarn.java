package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "paavu_yarns")
public class PaavuYarn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paavu_id", nullable = false)
    private Long paavuId;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String color;

    @Column(name = "yarn_size", nullable = false)
    private String yarnSize;

    @Column(name = "required_kg", nullable = false)
    private BigDecimal requiredKg;

    public PaavuYarn() {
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getYarnSize() {
        return yarnSize;
    }

    public void setYarnSize(String yarnSize) {
        this.yarnSize = yarnSize;
    }

    public BigDecimal getRequiredKg() {
        return requiredKg;
    }

    public void setRequiredKg(BigDecimal requiredKg) {
        this.requiredKg = requiredKg;
    }
}
