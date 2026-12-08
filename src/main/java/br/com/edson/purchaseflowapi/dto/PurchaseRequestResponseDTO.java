package br.com.edson.purchaseflowapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PurchaseRequestResponseDTO {
    private Long id;
    private String requesterName;
    private String description;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public PurchaseRequestResponseDTO(
            Long id,
            String requesterName,
            String description,
            BigDecimal amount,
            String status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.requesterName = requesterName;
        this.description = description;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }
}
