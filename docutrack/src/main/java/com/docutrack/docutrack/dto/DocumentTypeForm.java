package com.docutrack.docutrack.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DocumentTypeForm {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be 100 characters or fewer")
    private String name;

    @NotNull(message = "Fee is required")
    @DecimalMin(value = "1.00", message = "Fee must be at least 1.00")
    @Digits(integer = 6, fraction = 2, message = "Use at most 2 decimal places")
    private BigDecimal fee;

    @Size(max = 255, message = "Description must be 255 characters or fewer")
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}