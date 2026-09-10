package com.skytex.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductionReportResponse {

    private LocalDate from;
    private LocalDate to;
    private BigDecimal totalMeters = BigDecimal.ZERO;
    private int totalRolls;
    private List<DailyRow> byDay = new ArrayList<>();
    private List<GroupRow> byLoom = new ArrayList<>();
    private List<GroupRow> byCustomer = new ArrayList<>();
    private List<GroupRow> byDesign = new ArrayList<>();
    private List<RollRow> rolls = new ArrayList<>();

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

    public BigDecimal getTotalMeters() {
        return totalMeters;
    }

    public void setTotalMeters(BigDecimal totalMeters) {
        this.totalMeters = totalMeters;
    }

    public int getTotalRolls() {
        return totalRolls;
    }

    public void setTotalRolls(int totalRolls) {
        this.totalRolls = totalRolls;
    }

    public List<DailyRow> getByDay() {
        return byDay;
    }

    public void setByDay(List<DailyRow> byDay) {
        this.byDay = byDay;
    }

    public List<GroupRow> getByLoom() {
        return byLoom;
    }

    public void setByLoom(List<GroupRow> byLoom) {
        this.byLoom = byLoom;
    }

    public List<GroupRow> getByCustomer() {
        return byCustomer;
    }

    public void setByCustomer(List<GroupRow> byCustomer) {
        this.byCustomer = byCustomer;
    }

    public List<GroupRow> getByDesign() {
        return byDesign;
    }

    public void setByDesign(List<GroupRow> byDesign) {
        this.byDesign = byDesign;
    }

    public List<RollRow> getRolls() {
        return rolls;
    }

    public void setRolls(List<RollRow> rolls) {
        this.rolls = rolls;
    }

    public static class DailyRow {
        private LocalDate date;
        private int rollCount;
        private BigDecimal meters = BigDecimal.ZERO;

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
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

    public static class GroupRow {
        private String key;
        private String label;
        private int rollCount;
        private BigDecimal meters = BigDecimal.ZERO;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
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

    public static class RollRow {
        private String rollId;
        private LocalDate producedOn;
        private BigDecimal meters;
        private String loomNumber;
        private String customerName;
        private String designNumber;
        private String status;
        private boolean firstPiece;

        public String getRollId() {
            return rollId;
        }

        public void setRollId(String rollId) {
            this.rollId = rollId;
        }

        public LocalDate getProducedOn() {
            return producedOn;
        }

        public void setProducedOn(LocalDate producedOn) {
            this.producedOn = producedOn;
        }

        public BigDecimal getMeters() {
            return meters;
        }

        public void setMeters(BigDecimal meters) {
            this.meters = meters;
        }

        public String getLoomNumber() {
            return loomNumber;
        }

        public void setLoomNumber(String loomNumber) {
            this.loomNumber = loomNumber;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getDesignNumber() {
            return designNumber;
        }

        public void setDesignNumber(String designNumber) {
            this.designNumber = designNumber;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public boolean isFirstPiece() {
            return firstPiece;
        }

        public void setFirstPiece(boolean firstPiece) {
            this.firstPiece = firstPiece;
        }
    }
}
