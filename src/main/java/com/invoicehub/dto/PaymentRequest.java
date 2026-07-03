package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Payment record request")
public record PaymentRequest(
        @Schema(description = "Invoice ID receiving the payment", example = "1")
        @NotNull Long invoiceId,
        @Schema(description = "Payment amount", example = "250")
        @NotNull @Min(0) Double amount,
        @Schema(description = "Payment date", example = "2026-06-29")
        @NotNull LocalDate paymentDate,
        @Schema(description = "Payment method", example = "BANK_TRANSFER")
        @NotBlank String method,
        @Schema(description = "Optional payment note", example = "First instalment")
        String note
) {
}
