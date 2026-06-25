package com.invoicehub.service;

import com.invoicehub.dto.InvoiceRequest;
import com.invoicehub.dto.InvoiceResponse;
import com.invoicehub.entity.*;
import com.invoicehub.exception.BadRequestException;
import com.invoicehub.exception.ResourceNotFoundException;
import com.invoicehub.repository.CustomerRepository;
import com.invoicehub.repository.InvoiceRepository;
import com.invoicehub.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final PaymentRepository paymentRepository;

    public List<InvoiceResponse> findAll() {
        refreshOverdueStatuses();
        return invoiceRepository.findAll().stream().map(this::map).toList();
    }

    public InvoiceResponse findById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
        updateOverdueStatus(invoice);
        return map(invoiceRepository.save(invoice));
    }

    public InvoiceResponse create(InvoiceRequest request) {
        if (request.dueDate().isBefore(request.issueDate())) {
            throw new BadRequestException("Due date cannot be before issue date");
        }

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        double vatRate = customer.getVatRate();
        double vatAmount = round2(request.subTotal() * vatRate / 100.0);
        double total = round2(request.subTotal() + vatAmount);

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .customer(customer)
                .issueDate(request.issueDate())
                .dueDate(request.dueDate())
                .subTotal(round2(request.subTotal()))
                .vatRate(vatRate)
                .vatAmount(vatAmount)
                .totalAmount(total)
                .status(InvoiceStatus.PENDING)
                .notes(request.notes())
                .build();

        return map(invoiceRepository.save(invoice));
    }

    public InvoiceResponse update(Long id, InvoiceRequest request) {
        if (request.dueDate().isBefore(request.issueDate())) {
            throw new BadRequestException("Due date cannot be before issue date");
        }

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        double vatRate = customer.getVatRate();
        double vatAmount = round2(request.subTotal() * vatRate / 100.0);
        double total = round2(request.subTotal() + vatAmount);

        invoice.setCustomer(customer);
        invoice.setIssueDate(request.issueDate());
        invoice.setDueDate(request.dueDate());
        invoice.setSubTotal(round2(request.subTotal()));
        invoice.setVatRate(vatRate);
        invoice.setVatAmount(vatAmount);
        invoice.setTotalAmount(total);
        invoice.setNotes(request.notes());

        recalculateStatus(invoice);
        return map(invoiceRepository.save(invoice));
    }

    public void delete(Long id) {
        if (!invoiceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Invoice not found with id: " + id);
        }
        invoiceRepository.deleteById(id);
    }

    public List<InvoiceResponse> byStatus(String status) {
        refreshOverdueStatuses();
        InvoiceStatus invoiceStatus = InvoiceStatus.valueOf(status.toUpperCase());
        return invoiceRepository.findByStatus(invoiceStatus).stream().map(this::map).toList();
    }

    public void refreshOverdueStatuses() {
        List<Invoice> pending = invoiceRepository.findByStatus(InvoiceStatus.PENDING);
        LocalDate today = LocalDate.now();
        for (Invoice invoice : pending) {
            if (invoice.getDueDate().isBefore(today)) {
                invoice.setStatus(InvoiceStatus.OVERDUE);
                invoiceRepository.save(invoice);
            }
        }
    }

    private void updateOverdueStatus(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.PENDING && invoice.getDueDate().isBefore(LocalDate.now())) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        }
    }

    private void recalculateStatus(Invoice invoice) {
        double paid = paymentRepository.findByInvoiceId(invoice.getId()).stream().mapToDouble(Payment::getAmount).sum();
        double total = invoice.getTotalAmount();

        if (paid + 0.001 >= total) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (invoice.getDueDate().isBefore(LocalDate.now())) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        } else {
            invoice.setStatus(InvoiceStatus.PENDING);
        }
    }

    private String generateInvoiceNumber() {
        long count = invoiceRepository.count() + 1;
        return "INV-" + Year.now().getValue() + "-" + String.format("%03d", count);
    }

    public InvoiceResponse map(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCustomer().getId(),
                invoice.getCustomer().getName(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getSubTotal(),
                invoice.getVatRate(),
                invoice.getVatAmount(),
                invoice.getTotalAmount(),
                invoice.getStatus().name(),
                invoice.getNotes()
        );
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
