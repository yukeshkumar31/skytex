package com.skytex.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CreatePaavuRequest {

    private Long customerId;
    private Long weftImageId;
    private Long dobbyImageId;
    private String weftDesignNumber;
    private String dobbyDesignNumber;
    private BigDecimal orderMeters;
    private BigDecimal requiredWovenMeters;
    private List<YarnLineRequest> yarns = new ArrayList<>();

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getWeftImageId() {
        return weftImageId;
    }

    public void setWeftImageId(Long weftImageId) {
        this.weftImageId = weftImageId;
    }

    public Long getDobbyImageId() {
        return dobbyImageId;
    }

    public void setDobbyImageId(Long dobbyImageId) {
        this.dobbyImageId = dobbyImageId;
    }

    public String getWeftDesignNumber() {
        return weftDesignNumber;
    }

    public void setWeftDesignNumber(String weftDesignNumber) {
        this.weftDesignNumber = weftDesignNumber;
    }

    public String getDobbyDesignNumber() {
        return dobbyDesignNumber;
    }

    public void setDobbyDesignNumber(String dobbyDesignNumber) {
        this.dobbyDesignNumber = dobbyDesignNumber;
    }

    public BigDecimal getOrderMeters() {
        return orderMeters;
    }

    public void setOrderMeters(BigDecimal orderMeters) {
        this.orderMeters = orderMeters;
    }

    public BigDecimal getRequiredWovenMeters() {
        return requiredWovenMeters;
    }

    public void setRequiredWovenMeters(BigDecimal requiredWovenMeters) {
        this.requiredWovenMeters = requiredWovenMeters;
    }

    public List<YarnLineRequest> getYarns() {
        return yarns;
    }

    public void setYarns(List<YarnLineRequest> yarns) {
        this.yarns = yarns;
    }
}
