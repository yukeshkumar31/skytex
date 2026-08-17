package com.skytex.controller;

import com.skytex.entity.ClothImage;
import com.skytex.entity.Customer;
import com.skytex.entity.Design;

import java.util.List;

public class CatalogResponse {

    private List<LoomStatusResponse> looms;
    private List<Design> designs;
    private List<Customer> customers;
    private List<PaavuSummaryResponse> loadablePaavus;
    private List<ClothImage> clothImages;
    private String nextRollId;

    public CatalogResponse() {
    }

    public CatalogResponse(
            List<LoomStatusResponse> looms,
            List<Design> designs,
            List<Customer> customers,
            List<PaavuSummaryResponse> loadablePaavus,
            String nextRollId) {
        this(looms, designs, customers, loadablePaavus, List.of(), nextRollId);
    }

    public CatalogResponse(
            List<LoomStatusResponse> looms,
            List<Design> designs,
            List<Customer> customers,
            List<PaavuSummaryResponse> loadablePaavus,
            List<ClothImage> clothImages,
            String nextRollId) {
        this.looms = looms;
        this.designs = designs;
        this.customers = customers;
        this.loadablePaavus = loadablePaavus;
        this.clothImages = clothImages;
        this.nextRollId = nextRollId;
    }

    public List<LoomStatusResponse> getLooms() {
        return looms;
    }

    public void setLooms(List<LoomStatusResponse> looms) {
        this.looms = looms;
    }

    public List<Design> getDesigns() {
        return designs;
    }

    public void setDesigns(List<Design> designs) {
        this.designs = designs;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }

    public List<PaavuSummaryResponse> getLoadablePaavus() {
        return loadablePaavus;
    }

    public void setLoadablePaavus(List<PaavuSummaryResponse> loadablePaavus) {
        this.loadablePaavus = loadablePaavus;
    }

    public List<ClothImage> getClothImages() {
        return clothImages;
    }

    public void setClothImages(List<ClothImage> clothImages) {
        this.clothImages = clothImages;
    }

    public String getNextRollId() {
        return nextRollId;
    }

    public void setNextRollId(String nextRollId) {
        this.nextRollId = nextRollId;
    }
}
