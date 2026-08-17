package com.skytex.controller;

import com.skytex.entity.PaavuYarn;
import com.skytex.entity.YarnReceipt;

import java.util.ArrayList;
import java.util.List;

public class PaavuDetailResponse extends PaavuSummaryResponse {

    private List<PaavuYarn> yarns = new ArrayList<>();
    private List<YarnReceipt> receipts = new ArrayList<>();

    public List<PaavuYarn> getYarns() {
        return yarns;
    }

    public void setYarns(List<PaavuYarn> yarns) {
        this.yarns = yarns;
    }

    public List<YarnReceipt> getReceipts() {
        return receipts;
    }

    public void setReceipts(List<YarnReceipt> receipts) {
        this.receipts = receipts;
    }
}
