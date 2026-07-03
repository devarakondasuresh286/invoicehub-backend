package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Customer create or update request")
public record CustomerRequest(
        @Schema(description = "Customer name", example = "Acme Ltd")
        @NotBlank String name,
        @Schema(description = "Customer email", example = "billing@acme.example")
        @NotBlank @Email String email,
        @Schema(description = "Customer VAT number", example = "IE1234567A")
        @NotBlank String vatNumber,
        @Schema(description = "Customer country", example = "Ireland")
        @NotBlank String country,
        @Schema(description = "Customer city", example = "Dublin")
        @NotBlank String city,
        @Schema(description = "VAT percentage applied to invoices", example = "23")
        @Min(0) @Max(100) Double vatRate
) {
}
