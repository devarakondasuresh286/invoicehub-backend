package com.invoicehub.controller;

import com.invoicehub.dto.PaymentRequest;
import com.invoicehub.dto.PaymentResponse;
import com.invoicehub.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment listing and recording APIs")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @Operation(summary = "Get Payments", description = "Return all recorded invoice payments.")
    @ApiResponse(responseCode = "200", description = "Payments returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<PaymentResponse>> all() {
        return ResponseEntity.ok(paymentService.findAll());
    }

    @PostMapping
    @Operation(summary = "Record Payment", description = "Record a payment against an invoice and update invoice status when required.")
    @ApiResponse(responseCode = "200", description = "Payment recorded")
    @ApiResponse(responseCode = "400", description = "Invalid payment request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Invoice not found")
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.create(request));
    }
}
