package com.skytex.controller;

import java.math.BigDecimal;

public class CreateRollRequest {

    private String loomNumber;
    private String designNumber;
    private BigDecimal meters;
    private Boolean firstPieceChecked;

    public String getLoomNumber() {
        return loomNumber;
    }

    public void setLoomNumber(String loomNumber) {
        this.loomNumber = loomNumber;
    }

    public String getDesignNumber() {
        return designNumber;
    }

    public void setDesignNumber(String designNumber) {
        this.designNumber = designNumber;
    }

    public BigDecimal getMeters() {
        return meters;
    }

    public void setMeters(BigDecimal meters) {
        this.meters = meters;
    }

    public Boolean getFirstPieceChecked() {
        return firstPieceChecked;
    }

    public void setFirstPieceChecked(Boolean firstPieceChecked) {
        this.firstPieceChecked = firstPieceChecked;
    }
}
