package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Payment response")
public record PaymentResponse(
        @Schema(description = "Payment ID", example = "1")
        Long id,
        @Schema(description = "Invoice ID", example = "1")
        Long invoiceId,
        @Schema(description = "Invoice number", example = "INV-2026-001")
        String invoiceNumber,
        @Schema(description = "Customer name", example = "Acme Ltd")
        String customerName,
        @Schema(description = "Payment amount", example = "250")
        Double amount,
        @Schema(description = "Payment date", example = "2026-06-29")
        LocalDate paymentDate,
        @Schema(description = "Payment method", example = "BANK_TRANSFER")
        String method,
        @Schema(description = "Payment note", example = "First instalment")
        String note
) {
}
