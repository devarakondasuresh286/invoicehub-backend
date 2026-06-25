package com.invoicehub.config;

import com.invoicehub.entity.*;
import com.invoicehub.repository.CustomerRepository;
import com.invoicehub.repository.InvoiceRepository;
import com.invoicehub.repository.PaymentRepository;
import com.invoicehub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedBusinessData();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@invoicehub.app")) {
            userRepository.save(User.builder()
                    .fullName("Demo Admin")
                    .email("admin@invoicehub.app")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(RoleName.ROLE_ADMIN)
                    .active(true)
                    .build());
        }

        if (!userRepository.existsByEmail("demo@invoicehub.app")) {
            userRepository.save(User.builder()
                    .fullName("Demo User")
                    .email("demo@invoicehub.app")
                    .password(passwordEncoder.encode("User@123"))
                    .role(RoleName.ROLE_USER)
                    .active(true)
                    .build());
        }
    }

    private void seedBusinessData() {
        if (customerRepository.count() > 0 || invoiceRepository.count() > 0) {
            return;
        }

        Customer acme = customerRepository.save(Customer.builder()
                .name("Acme GmbH")
                .email("billing@acme.de")
                .vatNumber("DE123456789")
                .country("Germany")
                .city("Berlin")
                .vatRate(19.0)
                .build());

        Customer techCorp = customerRepository.save(Customer.builder()
                .name("TechCorp SAS")
                .email("finance@techcorp.fr")
                .vatNumber("FR98765432101")
                .country("France")
                .city("Paris")
                .vatRate(20.0)
                .build());

        Customer nordic = customerRepository.save(Customer.builder()
                .name("Nordic Solutions AB")
                .email("ap@nordic.se")
                .vatNumber("SE12345678901")
                .country("Sweden")
                .city("Stockholm")
                .vatRate(25.0)
                .build());

        Invoice inv1 = invoiceRepository.save(Invoice.builder()
                .invoiceNumber("INV-2026-001")
                .customer(acme)
                .issueDate(LocalDate.of(2026, 3, 1))
                .dueDate(LocalDate.of(2026, 3, 31))
                .subTotal(4800.0)
                .vatRate(acme.getVatRate())
                .vatAmount(912.0)
                .totalAmount(5712.0)
                .status(InvoiceStatus.PAID)
                .notes("Consulting services")
                .build());

        invoiceRepository.save(Invoice.builder()
                .invoiceNumber("INV-2026-002")
                .customer(techCorp)
                .issueDate(LocalDate.of(2026, 3, 15))
                .dueDate(LocalDate.of(2026, 4, 14))
                .subTotal(2375.0)
                .vatRate(techCorp.getVatRate())
                .vatAmount(475.0)
                .totalAmount(2850.0)
                .status(InvoiceStatus.PENDING)
                .notes("UX redesign")
                .build());

        Invoice inv3 = invoiceRepository.save(Invoice.builder()
                .invoiceNumber("INV-2026-003")
                .customer(nordic)
                .issueDate(LocalDate.of(2026, 2, 1))
                .dueDate(LocalDate.of(2026, 3, 3))
                .subTotal(3388.0)
                .vatRate(nordic.getVatRate())
                .vatAmount(847.0)
                .totalAmount(4235.0)
                .status(InvoiceStatus.OVERDUE)
                .notes("Subscription billing")
                .build());

        paymentRepository.saveAll(List.of(
                Payment.builder()
                        .invoice(inv1)
                        .amount(5712.0)
                        .paymentDate(LocalDate.of(2026, 3, 28))
                        .method(PaymentMethod.BANK_TRANSFER)
                        .note("Full payment")
                        .build(),
                Payment.builder()
                        .invoice(inv3)
                        .amount(1000.0)
                        .paymentDate(LocalDate.of(2026, 3, 10))
                        .method(PaymentMethod.BANK_TRANSFER)
                        .note("Partial payment")
                        .build()
        ));
    }
}
