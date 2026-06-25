package com.invoicehub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PaymentRequest(
        @NotNull Long invoiceId,
        @NotNull @Min(0) Double amount,
        @NotNull LocalDate paymentDate,
        @NotBlank String method,
        String note
) {
}
