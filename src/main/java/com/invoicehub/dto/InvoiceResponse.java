package com.invoicehub.dto;

import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        String invoiceNumber,
        Long customerId,
        String customerName,
        LocalDate issueDate,
        LocalDate dueDate,
        Double subTotal,
        Double vatRate,
        Double vatAmount,
        Double totalAmount,
        String status,
        String notes
) {
}
