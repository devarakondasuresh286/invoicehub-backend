package com.invoicehub.service;

import com.invoicehub.dto.DashboardResponse;
import com.invoicehub.dto.InvoiceResponse;
import com.invoicehub.dto.ReportRowResponse;
import com.invoicehub.entity.Invoice;
import com.invoicehub.entity.InvoiceStatus;
import com.invoicehub.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public DashboardResponse getDashboard() {
        invoiceService.refreshOverdueStatuses();

        List<Invoice> invoices = invoiceRepository.findAll();
        double totalRevenue = invoices.stream().mapToDouble(Invoice::getTotalAmount).sum();
        double paidAmount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PAID).mapToDouble(Invoice::getTotalAmount).sum();
        double pendingAmount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PENDING).mapToDouble(Invoice::getTotalAmount).sum();
        double overdueAmount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.OVERDUE).mapToDouble(Invoice::getTotalAmount).sum();
        double totalVat = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PAID).mapToDouble(Invoice::getVatAmount).sum();

        long totalCount = invoices.size();
        long paidCount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PAID).count();
        long pendingCount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PENDING).count();
        long overdueCount = invoices.stream().filter(i -> i.getStatus() == InvoiceStatus.OVERDUE).count();

        List<InvoiceResponse> recent = invoiceRepository.findTop5ByOrderByIssueDateDesc().stream().map(invoiceService::map).toList();

        return new DashboardResponse(
                round2(totalRevenue),
                round2(paidAmount),
                round2(pendingAmount),
                round2(overdueAmount),
                round2(totalVat),
                totalCount,
                paidCount,
                pendingCount,
                overdueCount,
                recent
        );
    }

    public List<ReportRowResponse> monthlyBreakdown() {
        List<Invoice> invoices = invoiceRepository.findAll();
        Map<String, long[]> monthToCount = new TreeMap<>();
        Map<String, double[]> monthToMoney = new TreeMap<>();

        for (Invoice invoice : invoices) {
            String month = invoice.getIssueDate().getYear() + "-" + String.format("%02d", invoice.getIssueDate().getMonthValue());
            monthToCount.computeIfAbsent(month, key -> new long[1])[0]++;
            monthToMoney.computeIfAbsent(month, key -> new double[2]);
            monthToMoney.get(month)[0] += invoice.getTotalAmount();
            monthToMoney.get(month)[1] += invoice.getVatAmount();
        }

        List<ReportRowResponse> rows = new ArrayList<>();
        for (String month : monthToCount.keySet()) {
            rows.add(new ReportRowResponse(
                    month,
                    monthToCount.get(month)[0],
                    round2(monthToMoney.get(month)[0]),
                    round2(monthToMoney.get(month)[1])
            ));
        }

        return rows;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
