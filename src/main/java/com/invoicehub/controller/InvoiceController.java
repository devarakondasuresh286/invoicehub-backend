package com.invoicehub.controller;

import com.invoicehub.dto.InvoiceRequest;
import com.invoicehub.dto.InvoiceResponse;
import com.invoicehub.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Invoice management and PDF export APIs")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    @Operation(summary = "Get All Invoices", description = "Return all invoices with calculated totals and current statuses.")
    @ApiResponse(responseCode = "200", description = "Invoices returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<InvoiceResponse>> all() {
        return ResponseEntity.ok(invoiceService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Invoice By ID", description = "Return one invoice by database ID.")
    @ApiResponse(responseCode = "200", description = "Invoice returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<InvoiceResponse> byId(
            @Parameter(description = "Invoice ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.findById(id));
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Download Invoice PDF", description = "Download a VAT invoice PDF for the selected invoice.")
    @ApiResponse(responseCode = "200", description = "Invoice PDF generated")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<byte[]> downloadPdf(
            @Parameter(description = "Invoice ID", required = true) @PathVariable Long id) {
        InvoiceResponse invoice = invoiceService.findById(id);
        byte[] pdf = invoiceService.generatePdf(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + invoice.invoiceNumber() + ".pdf")
                .body(pdf);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get Invoices By Status", description = "Return invoices filtered by PAID, PENDING, or OVERDUE status.")
    @ApiResponse(responseCode = "200", description = "Invoices returned")
    @ApiResponse(responseCode = "400", description = "Invalid invoice status")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<InvoiceResponse>> byStatus(
            @Parameter(description = "Invoice status: PAID, PENDING, or OVERDUE", required = true) @PathVariable String status) {
        return ResponseEntity.ok(invoiceService.byStatus(status));
    }

    @PostMapping
    @Operation(summary = "Create Invoice", description = "Create an invoice and calculate VAT using the selected customer's VAT rate.")
    @ApiResponse(responseCode = "200", description = "Invoice created")
    @ApiResponse(responseCode = "400", description = "Invalid invoice request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody InvoiceRequest request) {
        return ResponseEntity.ok(invoiceService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Invoice", description = "Update an invoice and recalculate VAT totals using existing invoice rules.")
    @ApiResponse(responseCode = "200", description = "Invoice updated")
    @ApiResponse(responseCode = "400", description = "Invalid invoice request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<InvoiceResponse> update(
            @Parameter(description = "Invoice ID", required = true) @PathVariable Long id,
            @Valid @RequestBody InvoiceRequest request) {
        return ResponseEntity.ok(invoiceService.update(id, request));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Change Invoice Status", description = "Change an invoice status to PAID, PENDING, or OVERDUE.")
    @ApiResponse(responseCode = "200", description = "Invoice status updated")
    @ApiResponse(responseCode = "400", description = "Invalid invoice status")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<InvoiceResponse> updateStatus(
            @Parameter(description = "Invoice ID", required = true) @PathVariable Long id,
            @RequestBody java.util.Map<String, String> payload) {
        return ResponseEntity.ok(invoiceService.updateStatus(id, payload.get("status")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Invoice", description = "Delete an existing invoice.")
    @ApiResponse(responseCode = "204", description = "Invoice deleted")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Invoice ID", required = true) @PathVariable Long id) {
        invoiceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
