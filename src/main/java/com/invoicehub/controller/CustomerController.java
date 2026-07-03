package com.invoicehub.controller;

import com.invoicehub.dto.CustomerRequest;
import com.invoicehub.dto.CustomerResponse;
import com.invoicehub.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management APIs")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "Get All Customers", description = "Return all customers, optionally filtered by a search term.")
    @ApiResponse(responseCode = "200", description = "Customers returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<List<CustomerResponse>> all(
            @Parameter(description = "Optional search term for customer name, email, VAT number, country, or city")
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(customerService.findAll(search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Customer By ID", description = "Return one customer by database ID.")
    @ApiResponse(responseCode = "200", description = "Customer returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<CustomerResponse> byId(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create Customer", description = "Create a customer with VAT details.")
    @ApiResponse(responseCode = "200", description = "Customer created")
    @ApiResponse(responseCode = "400", description = "Invalid customer request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Customer", description = "Update an existing customer.")
    @ApiResponse(responseCode = "200", description = "Customer updated")
    @ApiResponse(responseCode = "400", description = "Invalid customer request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<CustomerResponse> update(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Customer", description = "Delete an existing customer.")
    @ApiResponse(responseCode = "204", description = "Customer deleted")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Customer ID", required = true) @PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
