package com.invoicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String vatNumber,
        @NotBlank String country,
        @NotBlank String city,
        @Min(0) @Max(100) Double vatRate
) {
}
