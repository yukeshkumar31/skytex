package com.skytex.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DeliveryLineResponse {

    private String designNumber;
    private String clothImageUrl;
    private int rollCount;
    private BigDecimal totalMeters;
    private List<String> rollIds = new ArrayList<>();

    public String getDesignNumber() {
        return designNumber;
    }

    public void setDesignNumber(String designNumber) {
        this.designNumber = designNumber;
    }

    public String getClothImageUrl() {
        return clothImageUrl;
    }

    public void setClothImageUrl(String clothImageUrl) {
        this.clothImageUrl = clothImageUrl;
    }

    public int getRollCount() {
        return rollCount;
    }

    public void setRollCount(int rollCount) {
        this.rollCount = rollCount;
    }

    public BigDecimal getTotalMeters() {
        return totalMeters;
    }

    public void setTotalMeters(BigDecimal totalMeters) {
        this.totalMeters = totalMeters;
    }

    public List<String> getRollIds() {
        return rollIds;
    }

    public void setRollIds(List<String> rollIds) {
        this.rollIds = rollIds;
    }
}
