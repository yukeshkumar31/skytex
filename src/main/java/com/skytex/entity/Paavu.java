package com.skytex.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "paavus")
public class Paavu {

    public static final String OPEN = "OPEN";
    public static final String IN_GROUND = "IN_GROUND";
    public static final String MOUNTED = "MOUNTED";
    public static final String KNOTTING = "KNOTTING";
    public static final String RUNNING = "RUNNING";
    public static final String RUN_OUT = "RUN_OUT";
    public static final String UNLOADED = "UNLOADED";
    public static final String COMPLETED = "COMPLETED";
    /** @deprecated prefer MOUNTED / RUNNING */
    public static final String LOADED = "LOADED";

    public static final List<String> ON_LOOM = List.of(MOUNTED, KNOTTING, RUNNING, RUN_OUT, LOADED);
    public static final List<String> LOADABLE = List.of(OPEN, IN_GROUND, UNLOADED);
    public static final List<String> ALL = List.of(
            OPEN, IN_GROUND, MOUNTED, KNOTTING, RUNNING, RUN_OUT, UNLOADED, COMPLETED);

    public static boolean isOnLoom(String status) {
        return status != null && ON_LOOM.contains(status);
    }

    public static boolean isLoadable(String status) {
        return status != null && LOADABLE.contains(status);
    }

    @Id
    private Long id;

    @Column(name = "paavu_code", nullable = false, unique = true)
    private String paavuCode;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "weft_design_number", nullable = false)
    private String weftDesignNumber;

    @Column(name = "dobby_design_number", nullable = false)
    private String dobbyDesignNumber;

    @Column(name = "cloth_image_url", nullable = false)
    private String clothImageUrl;

    @Column(name = "weft_image_url", nullable = false)
    private String weftImageUrl;

    @Column(name = "dobby_image_url", nullable = false)
    private String dobbyImageUrl;

    @Column(name = "order_meters", nullable = false)
    private BigDecimal orderMeters;

    @Column(name = "required_woven_meters", nullable = false)
    private BigDecimal requiredWovenMeters;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Paavu() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPaavuCode() {
        return paavuCode;
    }

    public void setPaavuCode(String paavuCode) {
        this.paavuCode = paavuCode;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

    public String getClothImageUrl() {
        return clothImageUrl;
    }

    public void setClothImageUrl(String clothImageUrl) {
        this.clothImageUrl = clothImageUrl;
    }

    public String getWeftImageUrl() {
        return weftImageUrl;
    }

    public void setWeftImageUrl(String weftImageUrl) {
        this.weftImageUrl = weftImageUrl;
    }

    public String getDobbyImageUrl() {
        return dobbyImageUrl;
    }

    public void setDobbyImageUrl(String dobbyImageUrl) {
        this.dobbyImageUrl = dobbyImageUrl;
    }

    public BigDecimal getOrderMeters() {
        return orderMeters;
    }

    public void setOrderMeters(BigDecimal orderMeters) {
        this.orderMeters = orderMeters;
    }

    public BigDecimal getRequiredWovenMeters() {
        return requiredWovenMeters;
    }

    public void setRequiredWovenMeters(BigDecimal requiredWovenMeters) {
        this.requiredWovenMeters = requiredWovenMeters;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
