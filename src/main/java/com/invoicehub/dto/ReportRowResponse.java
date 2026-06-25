package com.invoicehub.dto;

public record ReportRowResponse(
        String month,
        Long invoices,
        Double revenue,
        Double vat
) {
}
