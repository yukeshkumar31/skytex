package com.skytex.controller;

import java.math.BigDecimal;

public class YarnLineRequest {

    private String role;
    private String color;
    private String yarnSize;
    private BigDecimal requiredKg;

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
