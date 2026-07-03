package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Admin user response")
public record AdminUserResponse(
        @Schema(description = "User ID", example = "1")
        Long id,
        @Schema(description = "User full name", example = "Demo User")
        String fullName,
        @Schema(description = "User email", example = "demo@invoicehub.app")
        String email,
        @Schema(description = "User role", example = "ROLE_USER")
        String role,
        @Schema(description = "Whether the user account is active", example = "true")
        boolean active
) {
}
