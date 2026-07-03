package com.invoicehub.service;

import com.invoicehub.dto.CustomerRequest;
import com.invoicehub.dto.CustomerResponse;
import com.invoicehub.entity.Customer;
import com.invoicehub.exception.ResourceNotFoundException;
import com.invoicehub.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerResponse> findAll(String search) {
        if (search != null && !search.isBlank()) {
            return customerRepository.findByNameContainingIgnoreCase(search.trim()).stream().map(this::map).toList();
        }

        return customerRepository.findAll().stream().map(this::map).toList();
    }

    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return map(customer);
    }

    public CustomerResponse create(CustomerRequest request) {
        Customer customer = Customer.builder()
                .name(request.name())
                .email(request.email())
                .vatNumber(request.vatNumber())
                .country(request.country())
                .city(request.city())
                .vatRate(request.vatRate())
                .build();
        return map(customerRepository.save(customer));
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setVatNumber(request.vatNumber());
        customer.setCountry(request.country());
        customer.setCity(request.city());
        customer.setVatRate(request.vatRate());

        return map(customerRepository.save(customer));
    }

    public void delete(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    private CustomerResponse map(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getVatNumber(),
                customer.getCountry(),
                customer.getCity(),
                customer.getVatRate()
        );
    }
}
