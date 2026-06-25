package com.invoicehub.service;

import com.invoicehub.dto.PaymentRequest;
import com.invoicehub.dto.PaymentResponse;
import com.invoicehub.entity.*;
import com.invoicehub.exception.BadRequestException;
import com.invoicehub.exception.ResourceNotFoundException;
import com.invoicehub.repository.InvoiceRepository;
import com.invoicehub.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    public List<PaymentResponse> findAll() {
        return paymentRepository.findAll().stream().map(this::map).toList();
    }

    public PaymentResponse create(PaymentRequest request) {
        Invoice invoice = invoiceRepository.findById(request.invoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + request.invoiceId()));

        if (request.amount() <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero");
        }

        double paidSoFar = paymentRepository.findByInvoiceId(invoice.getId()).stream().mapToDouble(Payment::getAmount).sum();
        double remaining = invoice.getTotalAmount() - paidSoFar;
        if (request.amount() > remaining + 0.001) {
            throw new BadRequestException("Payment exceeds remaining invoice amount");
        }

        PaymentMethod method = parseMethod(request.method());

        Payment payment = Payment.builder()
                .invoice(invoice)
                .amount(round2(request.amount()))
                .paymentDate(request.paymentDate() == null ? LocalDate.now() : request.paymentDate())
                .method(method)
                .note(request.note())
                .build();

        Payment saved = paymentRepository.save(payment);
        updateInvoiceStatus(invoice);

        return map(saved);
    }

    private void updateInvoiceStatus(Invoice invoice) {
        double paid = paymentRepository.findByInvoiceId(invoice.getId()).stream().mapToDouble(Payment::getAmount).sum();
        if (paid + 0.001 >= invoice.getTotalAmount()) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (invoice.getDueDate().isBefore(LocalDate.now())) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        } else {
            invoice.setStatus(InvoiceStatus.PENDING);
        }
        invoiceRepository.save(invoice);
    }

    private PaymentMethod parseMethod(String value) {
        try {
            return PaymentMethod.valueOf(value.toUpperCase().replace(' ', '_'));
        } catch (Exception ignored) {
            throw new BadRequestException("Invalid payment method: " + value);
        }
    }

    private PaymentResponse map(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getInvoice().getId(),
                payment.getInvoice().getInvoiceNumber(),
                payment.getInvoice().getCustomer().getName(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getMethod().name(),
                payment.getNote()
        );
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
