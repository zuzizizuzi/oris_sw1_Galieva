package ru.itis.astro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AstroServiceItem {
    private Long id;
    private Long masterId;
    private Long specializationId;
    private String title;
    private String description;
    private BigDecimal price;
    private boolean active;
    private LocalDateTime createdAt;

    public AstroServiceItem() {
    }

    public AstroServiceItem(Long id, Long masterId, Long specializationId, String title, String description, BigDecimal price, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.masterId = masterId;
        this.specializationId = specializationId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMasterId() { return masterId; }
    public void setMasterId(Long masterId) { this.masterId = masterId; }

    public Long getSpecializationId() { return specializationId; }
    public void setSpecializationId(Long specializationId) { this.specializationId = specializationId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}