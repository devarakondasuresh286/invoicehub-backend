package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Invoice status chart metric")
public record InvoiceStatusMetricResponse(
        @Schema(description = "Invoice status", example = "PAID")
        String status,
        @Schema(description = "Number of invoices with this status", example = "7")
        Long count
) {
}
