package com.skytex.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CreateBillRequest {

    private Long customerId;
    private String notes;
    private List<CreateBillItemRequest> items = new ArrayList<>();

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<CreateBillItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CreateBillItemRequest> items) {
        this.items = items;
    }

    public static class CreateBillItemRequest {
        private Long paavuId;
        private BigDecimal ratePerMeter;
        private String designNumber;

        public Long getPaavuId() {
            return paavuId;
        }

        public void setPaavuId(Long paavuId) {
            this.paavuId = paavuId;
        }

        public BigDecimal getRatePerMeter() {
            return ratePerMeter;
        }

        public void setRatePerMeter(BigDecimal ratePerMeter) {
            this.ratePerMeter = ratePerMeter;
        }

        public String getDesignNumber() {
            return designNumber;
        }

        public void setDesignNumber(String designNumber) {
            this.designNumber = designNumber;
        }
    }
}
