package com.invoicehub.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record InvoiceRequest(
        @NotNull Long customerId,
        @NotNull @FutureOrPresent LocalDate issueDate,
        @NotNull LocalDate dueDate,
        @NotNull @Min(0) Double subTotal,
        String notes
) {
}
