package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Invoice response with calculated VAT and status")
public record InvoiceResponse(
        @Schema(description = "Invoice ID", example = "1")
        Long id,
        @Schema(description = "Generated invoice number", example = "INV-2026-001")
        String invoiceNumber,
        @Schema(description = "Customer ID", example = "1")
        Long customerId,
        @Schema(description = "Customer name", example = "Acme Ltd")
        String customerName,
        @Schema(description = "Invoice issue date", example = "2026-06-29")
        LocalDate issueDate,
        @Schema(description = "Invoice due date", example = "2026-07-29")
        LocalDate dueDate,
        @Schema(description = "Subtotal before VAT", example = "1000")
        Double subTotal,
        @Schema(description = "VAT percentage", example = "23")
        Double vatRate,
        @Schema(description = "Calculated VAT amount", example = "230")
        Double vatAmount,
        @Schema(description = "Total amount including VAT", example = "1230")
        Double totalAmount,
        @Schema(description = "Invoice status", example = "PENDING")
        String status,
        @Schema(description = "Invoice notes", example = "Payment due within 30 days")
        String notes
) {
}
