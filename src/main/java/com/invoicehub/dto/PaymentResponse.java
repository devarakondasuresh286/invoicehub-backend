32package com.invoicehub.dto;

import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        Long invoiceId,
        String invoiceNumber,
        String customerName,
        Double amount,
        LocalDate paymentDate,
        String method,
        String note
) {
}
