package com.skytex.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PaavuProgressReportResponse {

    private int totalPaavus;
    private BigDecimal totalOrderedMeters = BigDecimal.ZERO;
    private BigDecimal totalProducedMeters = BigDecimal.ZERO;
    private BigDecimal totalDeliveredMeters = BigDecimal.ZERO;
    private BigDecimal totalCutMeters = BigDecimal.ZERO;
    private BigDecimal totalBillableMeters = BigDecimal.ZERO;
    private List<StatusCount> byStatus = new ArrayList<>();
    private List<PaavuRow> rows = new ArrayList<>();

    public int getTotalPaavus() {
        return totalPaavus;
    }

    public void setTotalPaavus(int totalPaavus) {
        this.totalPaavus = totalPaavus;
    }

    public BigDecimal getTotalOrderedMeters() {
        return totalOrderedMeters;
    }

    public void setTotalOrderedMeters(BigDecimal totalOrderedMeters) {
        this.totalOrderedMeters = totalOrderedMeters;
    }

    public BigDecimal getTotalProducedMeters() {
        return totalProducedMeters;
    }

    public void setTotalProducedMeters(BigDecimal totalProducedMeters) {
        this.totalProducedMeters = totalProducedMeters;
    }

    public BigDecimal getTotalDeliveredMeters() {
        return totalDeliveredMeters;
    }

    public void setTotalDeliveredMeters(BigDecimal totalDeliveredMeters) {
        this.totalDeliveredMeters = totalDeliveredMeters;
    }

    public BigDecimal getTotalCutMeters() {
        return totalCutMeters;
    }

    public void setTotalCutMeters(BigDecimal totalCutMeters) {
        this.totalCutMeters = totalCutMeters;
    }

    public BigDecimal getTotalBillableMeters() {
        return totalBillableMeters;
    }

    public void setTotalBillableMeters(BigDecimal totalBillableMeters) {
        this.totalBillableMeters = totalBillableMeters;
    }

    public List<StatusCount> getByStatus() {
        return byStatus;
    }

    public void setByStatus(List<StatusCount> byStatus) {
        this.byStatus = byStatus;
    }

    public List<PaavuRow> getRows() {
        return rows;
    }

    public void setRows(List<PaavuRow> rows) {
        this.rows = rows;
    }

    public static class StatusCount {
        private String status;
        private int count;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    public static class PaavuRow {
        private Long paavuId;
        private String paavuCode;
        private String customerName;
        private String status;
        private String weftDesignNumber;
        private String dobbyDesignNumber;
        private BigDecimal orderedMeters;
        private BigDecimal producedMeters;
        private BigDecimal deliveredMeters;
        private BigDecimal cutMeters;
        private BigDecimal billableMeters;
        private long rollCount;

        public Long getPaavuId() {
            return paavuId;
        }

        public void setPaavuId(Long paavuId) {
            this.paavuId = paavuId;
        }

        public String getPaavuCode() {
            return paavuCode;
        }

        public void setPaavuCode(String paavuCode) {
            this.paavuCode = paavuCode;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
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

        public BigDecimal getOrderedMeters() {
            return orderedMeters;
        }

        public void setOrderedMeters(BigDecimal orderedMeters) {
            this.orderedMeters = orderedMeters;
        }

        public BigDecimal getProducedMeters() {
            return producedMeters;
        }

        public void setProducedMeters(BigDecimal producedMeters) {
            this.producedMeters = producedMeters;
        }

        public BigDecimal getDeliveredMeters() {
            return deliveredMeters;
        }

        public void setDeliveredMeters(BigDecimal deliveredMeters) {
            this.deliveredMeters = deliveredMeters;
        }

        public BigDecimal getCutMeters() {
            return cutMeters;
        }

        public void setCutMeters(BigDecimal cutMeters) {
            this.cutMeters = cutMeters;
        }

        public BigDecimal getBillableMeters() {
            return billableMeters;
        }

        public void setBillableMeters(BigDecimal billableMeters) {
            this.billableMeters = billableMeters;
        }

        public long getRollCount() {
            return rollCount;
        }

        public void setRollCount(long rollCount) {
            this.rollCount = rollCount;
        }
    }
}
