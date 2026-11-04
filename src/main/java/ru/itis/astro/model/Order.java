package ru.itis.astro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private Long id;
    private Long clientId;
    private Long serviceId;
    private Long matrixId;
    private BigDecimal priceAtPurchase;
    private String clientQuestion;
    private String masterResponse;
    private String status; // NEW, IN_PROGRESS, COMPLETED, CANCELLED
    private LocalDateTime createdAt;

    public Order() {
    }

    public Order(Long id, Long clientId, Long serviceId, Long matrixId, BigDecimal priceAtPurchase, String clientQuestion, String masterResponse, String status, LocalDateTime createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.serviceId = serviceId;
        this.matrixId = matrixId;
        this.priceAtPurchase = priceAtPurchase;
        this.clientQuestion = clientQuestion;
        this.masterResponse = masterResponse;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }

    public Long getMatrixId() { return matrixId; }
    public void setMatrixId(Long matrixId) { this.matrixId = matrixId; }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }

    public String getClientQuestion() { return clientQuestion; }
    public void setClientQuestion(String clientQuestion) { this.clientQuestion = clientQuestion; }

    public String getMasterResponse() { return masterResponse; }
    public void setMasterResponse(String masterResponse) { this.masterResponse = masterResponse; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}