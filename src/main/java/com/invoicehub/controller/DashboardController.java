package com.invoicehub.controller;

import com.invoicehub.dto.DashboardChartsResponse;
import com.invoicehub.dto.DashboardResponse;
import com.invoicehub.dto.ReportRowResponse;
import com.invoicehub.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Reports", description = "Dashboard, reporting, VAT, and CSV export APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(
            tags = "Dashboard",
            summary = "Dashboard Summary",
            description = "Return revenue, invoice, VAT, and recent invoice dashboard totals.")
    @ApiResponse(responseCode = "200", description = "Dashboard summary returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @GetMapping("/dashboard/charts")
    @Operation(
            tags = "Dashboard",
            summary = "Dashboard Charts",
            description = "Return monthly revenue, invoice status distribution, and customer growth chart data.")
    @ApiResponse(responseCode = "200", description = "Dashboard chart data returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<DashboardChartsResponse> dashboardCharts() {
        return ResponseEntity.ok(dashboardService.getDashboardCharts());
    }

    @GetMapping("/monthly")
    @Operation(summary = "Monthly Report", description = "Return monthly invoice, revenue, and VAT totals.")
    @ApiResponse(responseCode = "200", description = "Monthly report returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<ReportRowResponse>> monthly() {
        return ResponseEntity.ok(dashboardService.monthlyBreakdown());
    }

    @GetMapping("/vat")
    @Operation(summary = "VAT Report", description = "Return VAT totals grouped by month.")
    @ApiResponse(responseCode = "200", description = "VAT report returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<ReportRowResponse>> vat() {
        return ResponseEntity.ok(dashboardService.monthlyBreakdown());
    }

    @GetMapping("/export")
    @Operation(summary = "CSV Export", description = "Download the monthly report as a CSV file.")
    @ApiResponse(responseCode = "200", description = "CSV report generated")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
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
