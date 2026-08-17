package com.skytex.controller;

import java.util.ArrayList;
import java.util.List;

public class CreateDeliveryRequest {

    private List<String> rollIds = new ArrayList<>();
    private String notes;

    public List<String> getRollIds() {
        return rollIds;
    }

    public void setRollIds(List<String> rollIds) {
        this.rollIds = rollIds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
