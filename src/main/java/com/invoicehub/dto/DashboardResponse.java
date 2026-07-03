package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Dashboard summary response")
public record DashboardResponse(
        @Schema(description = "Total invoice revenue", example = "5000")
        Double totalRevenue,
        @Schema(description = "Total paid invoice amount", example = "3000")
        Double paidAmount,
        @Schema(description = "Total pending invoice amount", example = "1500")
        Double pendingAmount,
        @Schema(description = "Total overdue invoice amount", example = "500")
        Double overdueAmount,
        @Schema(description = "Total VAT collected from paid invoices", example = "690")
        Double totalVatCollected,
        @Schema(description = "Total invoice count", example = "12")
        Long totalInvoices,
        @Schema(description = "Paid invoice count", example = "7")
        Long paidInvoices,
        @Schema(description = "Pending invoice count", example = "4")
        Long pendingInvoices,
        @Schema(description = "Overdue invoice count", example = "1")
        Long overdueInvoices,
        @Schema(description = "Most recent invoices")
        List<InvoiceResponse> recentInvoices
) {
}
