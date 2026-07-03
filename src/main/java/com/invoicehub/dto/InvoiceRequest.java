package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Invoice create or update request")
public record InvoiceRequest(
        @Schema(description = "Customer ID for the invoice", example = "1")
        @NotNull Long customerId,
        @Schema(description = "Invoice issue date", example = "2026-06-29")
        @NotNull LocalDate issueDate,
        @Schema(description = "Invoice due date", example = "2026-07-29")
        @NotNull LocalDate dueDate,
        @Schema(description = "Invoice subtotal before VAT", example = "1000")
        @NotNull @Min(0) Double subTotal,
        @Schema(description = "Optional invoice notes", example = "Payment due within 30 days")
        String notes
) {
}
