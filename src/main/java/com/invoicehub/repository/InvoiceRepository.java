package com.invoicehub.repository;

import com.invoicehub.entity.Invoice;
import com.invoicehub.entity.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findTop5ByOrderByIssueDateDesc();

    List<Invoice> findByStatus(InvoiceStatus status);

    @Query("select coalesce(sum(i.totalAmount), 0) from Invoice i")
    Double totalRevenue();

    @Query("select coalesce(sum(i.vatAmount), 0) from Invoice i where i.status = com.invoicehub.entity.InvoiceStatus.PAID")
    Double totalVatCollected();

    List<Invoice> findByDueDateBeforeAndStatus(LocalDate date, InvoiceStatus status);
}
