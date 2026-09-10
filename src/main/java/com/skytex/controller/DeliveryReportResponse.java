package com.skytex.controller;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DeliveryReportResponse {

    private LocalDate from;
    private LocalDate to;
    private int challanCount;
    private int totalRolls;
    private BigDecimal totalMeters = BigDecimal.ZERO;
    private List<GroupRow> byCustomer = new ArrayList<>();
    private List<ChallanRow> challans = new ArrayList<>();

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public int getChallanCount() {
        return challanCount;
    }

    public void setChallanCount(int challanCount) {
        this.challanCount = challanCount;
    }

    public int getTotalRolls() {
        return totalRolls;
    }

    public void setTotalRolls(int totalRolls) {
        this.totalRolls = totalRolls;
    }

    public BigDecimal getTotalMeters() {
        return totalMeters;
    }

    public void setTotalMeters(BigDecimal totalMeters) {
        this.totalMeters = totalMeters;
    }

    public List<GroupRow> getByCustomer() {
        return byCustomer;
    }

    public void setByCustomer(List<GroupRow> byCustomer) {
        this.byCustomer = byCustomer;
    }

    public List<ChallanRow> getChallans() {
        return challans;
    }

    public void setChallans(List<ChallanRow> challans) {
        this.challans = challans;
    }

    public static class GroupRow {
        private String customerName;
        private int challanCount;
        private int rollCount;
        private BigDecimal meters = BigDecimal.ZERO;

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public int getChallanCount() {
            return challanCount;
        }

        public void setChallanCount(int challanCount) {
            this.challanCount = challanCount;
        }

        public int getRollCount() {
            return rollCount;
        }

        public void setRollCount(int rollCount) {
            this.rollCount = rollCount;
        }

        public BigDecimal getMeters() {
            return meters;
        }

        public void setMeters(BigDecimal meters) {
            this.meters = meters;
        }
    }

    public static class ChallanRow {
        private String challanNo;
        private String customerName;
        private Instant createdAt;
        private int rollCount;
        private BigDecimal meters = BigDecimal.ZERO;

        public String getChallanNo() {
            return challanNo;
        }

        public void setChallanNo(String challanNo) {
            this.challanNo = challanNo;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(Instant createdAt) {
            this.createdAt = createdAt;
        }

        public int getRollCount() {
            return rollCount;
        }

        public void setRollCount(int rollCount) {
            this.rollCount = rollCount;
        }

        public BigDecimal getMeters() {
            return meters;
        }

        public void setMeters(BigDecimal meters) {
            this.meters = meters;
        }
    }
}
