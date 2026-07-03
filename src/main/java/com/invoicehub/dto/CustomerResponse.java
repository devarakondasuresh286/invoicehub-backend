package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Customer response")
public record CustomerResponse(
        @Schema(description = "Customer ID", example = "1")
        Long id,
        @Schema(description = "Customer name", example = "Acme Ltd")
        String name,
        @Schema(description = "Customer email", example = "billing@acme.example")
        String email,
        @Schema(description = "Customer VAT number", example = "IE1234567A")
        String vatNumber,
        @Schema(description = "Customer country", example = "Ireland")
        String country,
        @Schema(description = "Customer city", example = "Dublin")
        String city,
        @Schema(description = "Customer VAT rate", example = "23")
        Double vatRate
) {
}
