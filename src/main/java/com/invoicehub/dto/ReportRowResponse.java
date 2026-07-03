package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Monthly report row")
public record ReportRowResponse(
        @Schema(description = "Report month", example = "2026-06")
        String month,
        @Schema(description = "Invoice count for the month", example = "4")
        Long invoices,
        @Schema(description = "Revenue for the month", example = "1500")
        Double revenue,
        @Schema(description = "VAT amount for the month", example = "345")
        Double vat
) {
}
