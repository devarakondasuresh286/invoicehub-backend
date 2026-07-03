package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Dashboard chart analytics response")
public record DashboardChartsResponse(
        @Schema(description = "Monthly invoice revenue chart values")
        List<MonthlyMetricResponse> monthlyRevenue,
        @Schema(description = "Invoice status distribution chart values")
        List<InvoiceStatusMetricResponse> invoiceStatus,
        @Schema(description = "Monthly customer registration chart values")
        List<MonthlyMetricResponse> customerGrowth
) {
}
