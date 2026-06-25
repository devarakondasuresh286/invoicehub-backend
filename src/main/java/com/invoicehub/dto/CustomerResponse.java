package com.invoicehub.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String vatNumber,
        String country,
        String city,
        Double vatRate
) {
}
