package com.skytex.controller;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoomReportResponse {

    private LocalDate from;
    private LocalDate to;
    private int loomCount;
    private int loadedCount;
    private int idleCount;
    private List<LoomRow> looms = new ArrayList<>();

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

    public int getLoomCount() {
        return loomCount;
    }

    public void setLoomCount(int loomCount) {
        this.loomCount = loomCount;
    }

    public int getLoadedCount() {
        return loadedCount;
    }

    public void setLoadedCount(int loadedCount) {
        this.loadedCount = loadedCount;
    }

    public int getIdleCount() {
        return idleCount;
    }

    public void setIdleCount(int idleCount) {
        this.idleCount = idleCount;
    }

    public List<LoomRow> getLooms() {
        return looms;
    }

    public void setLooms(List<LoomRow> looms) {
        this.looms = looms;
    }

    public static class LoomRow {
        private String loomNumber;
        private String name;
        private boolean loaded;
        private String currentPaavuCode;
        private String currentCustomerName;
        private String currentStatus;
        private long assignmentCount;
        private BigDecimal hoursLoaded = BigDecimal.ZERO;
        private Instant lastStartedAt;
        private Instant lastEndedAt;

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

        public boolean isLoaded() {
            return loaded;
        }

        public void setLoaded(boolean loaded) {
            this.loaded = loaded;
        }

        public String getCurrentPaavuCode() {
            return currentPaavuCode;
        }

        public void setCurrentPaavuCode(String currentPaavuCode) {
            this.currentPaavuCode = currentPaavuCode;
        }

        public String getCurrentCustomerName() {
            return currentCustomerName;
        }

        public void setCurrentCustomerName(String currentCustomerName) {
            this.currentCustomerName = currentCustomerName;
        }

        public String getCurrentStatus() {
            return currentStatus;
        }

        public void setCurrentStatus(String currentStatus) {
            this.currentStatus = currentStatus;
        }

        public long getAssignmentCount() {
            return assignmentCount;
        }

        public void setAssignmentCount(long assignmentCount) {
            this.assignmentCount = assignmentCount;
        }

        public BigDecimal getHoursLoaded() {
            return hoursLoaded;
        }

        public void setHoursLoaded(BigDecimal hoursLoaded) {
            this.hoursLoaded = hoursLoaded;
        }

        public Instant getLastStartedAt() {
            return lastStartedAt;
        }

        public void setLastStartedAt(Instant lastStartedAt) {
            this.lastStartedAt = lastStartedAt;
        }

        public Instant getLastEndedAt() {
            return lastEndedAt;
        }

        public void setLastEndedAt(Instant lastEndedAt) {
            this.lastEndedAt = lastEndedAt;
        }
    }
}
