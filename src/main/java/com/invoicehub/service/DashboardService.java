package com.invoicehub.service;

import com.invoicehub.dto.DashboardChartsResponse;
import com.invoicehub.dto.DashboardResponse;
import com.invoicehub.dto.InvoiceStatusMetricResponse;
import com.invoicehub.dto.InvoiceResponse;
import com.invoicehub.dto.MonthlyMetricResponse;
import com.invoicehub.dto.ReportRowResponse;
import com.invoicehub.entity.Customer;
import com.invoicehub.entity.Invoice;
import com.invoicehub.entity.InvoiceStatus;
import com.invoicehub.repository.CustomerRepository;
import com.invoicehub.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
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

    public DashboardChartsResponse getDashboardCharts() {
        invoiceService.refreshOverdueStatuses();

        List<Invoice> invoices = invoiceRepository.findAll();
        List<Customer> customers = customerRepository.findAll();
        List<YearMonth> months = lastTwelveMonths();

        return new DashboardChartsResponse(
                monthlyRevenue(invoices, months),
                invoiceStatus(invoices),
                customerGrowth(customers, months)
        );
    }

    private List<MonthlyMetricResponse> monthlyRevenue(List<Invoice> invoices, List<YearMonth> months) {
        Map<YearMonth, Double> revenueByMonth = new TreeMap<>();
        for (YearMonth month : months) {
            revenueByMonth.put(month, 0.0);
        }

        for (Invoice invoice : invoices) {
            YearMonth month = YearMonth.from(invoice.getIssueDate());
            if (revenueByMonth.containsKey(month)) {
                revenueByMonth.put(month, revenueByMonth.get(month) + invoice.getTotalAmount());
            }
        }

        return revenueByMonth.entrySet().stream()
                .map(entry -> new MonthlyMetricResponse(formatMonth(entry.getKey()), round2(entry.getValue())))
                .toList();
    }

    private List<InvoiceStatusMetricResponse> invoiceStatus(List<Invoice> invoices) {
        Map<InvoiceStatus, Long> counts = new EnumMap<>(InvoiceStatus.class);
        for (InvoiceStatus status : InvoiceStatus.values()) {
            counts.put(status, 0L);
        }

        for (Invoice invoice : invoices) {
            counts.put(invoice.getStatus(), counts.get(invoice.getStatus()) + 1);
        }

        return Arrays.stream(InvoiceStatus.values())
                .map(status -> new InvoiceStatusMetricResponse(status.name(), counts.get(status)))
                .toList();
    }

    private List<MonthlyMetricResponse> customerGrowth(List<Customer> customers, List<YearMonth> months) {
        Map<YearMonth, Long> customersByMonth = new TreeMap<>();
        for (YearMonth month : months) {
            customersByMonth.put(month, 0L);
        }

        for (Customer customer : customers) {
            YearMonth month = YearMonth.from(customer.getCreatedAt());
            if (customersByMonth.containsKey(month)) {
                customersByMonth.put(month, customersByMonth.get(month) + 1);
            }
        }

        return customersByMonth.entrySet().stream()
                .map(entry -> new MonthlyMetricResponse(formatMonth(entry.getKey()), entry.getValue().doubleValue()))
                .toList();
    }

    private List<YearMonth> lastTwelveMonths() {
        YearMonth currentMonth = YearMonth.now();
        List<YearMonth> months = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            months.add(currentMonth.minusMonths(i));
        }
        return months;
    }

    private String formatMonth(YearMonth month) {
        return month.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
