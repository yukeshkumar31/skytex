package com.skytex.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OverviewReportResponse {

    private LocalDate from;
    private LocalDate to;
    private int loomCount;
    private int loomsLoaded;
    private int loomsIdle;
    private int openPaavuCount;
    private int onLoomPaavuCount;
    private BigDecimal producedMeters = BigDecimal.ZERO;
    private int producedRolls;
    private BigDecimal deliveredMeters = BigDecimal.ZERO;
    private int deliveryChallans;
    private BigDecimal cutMeters = BigDecimal.ZERO;
    private BigDecimal cutCost = BigDecimal.ZERO;
    private BigDecimal billedAmount = BigDecimal.ZERO;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal balanceDue = BigDecimal.ZERO;
    private int shiftCount;
    private BigDecimal shiftHours = BigDecimal.ZERO;
    private int employeesOnShift;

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

    public int getLoomsLoaded() {
        return loomsLoaded;
    }

    public void setLoomsLoaded(int loomsLoaded) {
        this.loomsLoaded = loomsLoaded;
    }

    public int getLoomsIdle() {
        return loomsIdle;
    }

    public void setLoomsIdle(int loomsIdle) {
        this.loomsIdle = loomsIdle;
    }

    public int getOpenPaavuCount() {
        return openPaavuCount;
    }

    public void setOpenPaavuCount(int openPaavuCount) {
        this.openPaavuCount = openPaavuCount;
    }

    public int getOnLoomPaavuCount() {
        return onLoomPaavuCount;
    }

    public void setOnLoomPaavuCount(int onLoomPaavuCount) {
        this.onLoomPaavuCount = onLoomPaavuCount;
    }

    public BigDecimal getProducedMeters() {
        return producedMeters;
    }

    public void setProducedMeters(BigDecimal producedMeters) {
        this.producedMeters = producedMeters;
    }

    public int getProducedRolls() {
        return producedRolls;
    }

    public void setProducedRolls(int producedRolls) {
        this.producedRolls = producedRolls;
    }

    public BigDecimal getDeliveredMeters() {
        return deliveredMeters;
    }

    public void setDeliveredMeters(BigDecimal deliveredMeters) {
        this.deliveredMeters = deliveredMeters;
    }

    public int getDeliveryChallans() {
        return deliveryChallans;
    }

    public void setDeliveryChallans(int deliveryChallans) {
        this.deliveryChallans = deliveryChallans;
    }

    public BigDecimal getCutMeters() {
        return cutMeters;
    }

    public void setCutMeters(BigDecimal cutMeters) {
        this.cutMeters = cutMeters;
    }

    public BigDecimal getCutCost() {
        return cutCost;
    }

    public void setCutCost(BigDecimal cutCost) {
        this.cutCost = cutCost;
    }

    public BigDecimal getBilledAmount() {
        return billedAmount;
    }

    public void setBilledAmount(BigDecimal billedAmount) {
        this.billedAmount = billedAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getBalanceDue() {
        return balanceDue;
    }

    public void setBalanceDue(BigDecimal balanceDue) {
        this.balanceDue = balanceDue;
    }

    public int getShiftCount() {
        return shiftCount;
    }

    public void setShiftCount(int shiftCount) {
        this.shiftCount = shiftCount;
    }

    public BigDecimal getShiftHours() {
        return shiftHours;
    }

    public void setShiftHours(BigDecimal shiftHours) {
        this.shiftHours = shiftHours;
    }

    public int getEmployeesOnShift() {
        return employeesOnShift;
    }

    public void setEmployeesOnShift(int employeesOnShift) {
        this.employeesOnShift = employeesOnShift;
    }
}
