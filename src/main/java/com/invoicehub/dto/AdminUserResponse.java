package com.invoicehub.dto;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String role,
        boolean active
) {
}
