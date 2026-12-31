package br.com.edson.purchaseflowapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreatePurchaseRequestDTO {

    @NotBlank(message = "O campo de requesterName não pode estar em branco.")
    private String requesterName;

    @NotBlank(message = "O campo de description não pode estar em branco.")
    private String description;

    @NotNull(message = "O campo de amount não pode estar vazio.")
    @DecimalMin(value = "0.01",message = "Valor informado, mas menor que o mínimo permitido.")
    private BigDecimal amount;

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
}
