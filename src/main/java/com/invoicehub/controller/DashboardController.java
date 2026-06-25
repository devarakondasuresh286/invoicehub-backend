package com.invoicehub.controller;

import com.invoicehub.dto.DashboardResponse;
import com.invoicehub.dto.ReportRowResponse;
import com.invoicehub.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<ReportRowResponse>> monthly() {
        return ResponseEntity.ok(dashboardService.monthlyBreakdown());
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv() {
        List<ReportRowResponse> rows = dashboardService.monthlyBreakdown();

        StringBuilder builder = new StringBuilder("month,invoices,revenue,vat\n");
        for (ReportRowResponse row : rows) {
            builder.append(row.month()).append(",")
                    .append(row.invoices()).append(",")
                    .append(row.revenue()).append(",")
                    .append(row.vat()).append("\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoicehub-report.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(builder.toString());
    }
}
