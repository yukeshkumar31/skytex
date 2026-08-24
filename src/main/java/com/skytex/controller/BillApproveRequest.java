package com.skytex.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BillApproveRequest {

    private List<BillApproveLineRequest> lines = new ArrayList<>();

    public List<BillApproveLineRequest> getLines() {
        return lines;
    }

    public void setLines(List<BillApproveLineRequest> lines) {
        this.lines = lines;
    }

    public static class BillApproveLineRequest {
        private Long lineId;
        private BigDecimal approvedMeters;

        public Long getLineId() {
            return lineId;
        }

        public void setLineId(Long lineId) {
            this.lineId = lineId;
        }

        public BigDecimal getApprovedMeters() {
            return approvedMeters;
        }

        public void setApprovedMeters(BigDecimal approvedMeters) {
            this.approvedMeters = approvedMeters;
        }
    }
}
