package com.invoicehub.dto;

import java.util.List;

public record DashboardResponse(
        Double totalRevenue,
        Double paidAmount,
        Double pendingAmount,
        Double overdueAmount,
        Double totalVatCollected,
        Long totalInvoices,
        Long paidInvoices,
        Long pendingInvoices,
        Long overdueInvoices,
        List<InvoiceResponse> recentInvoices
) {
}
