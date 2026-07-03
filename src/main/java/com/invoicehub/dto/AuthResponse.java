package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing JWT and user profile details")
public record AuthResponse(
        @Schema(description = "JWT bearer token")
        String token,
        @Schema(description = "Authenticated user ID", example = "1")
        Long userId,
        @Schema(description = "Authenticated user's full name", example = "Demo User")
        String fullName,
        @Schema(description = "Authenticated user's email", example = "demo@invoicehub.app")
        String email,
        @Schema(description = "Authenticated user's role", example = "ROLE_USER")
        String role
) {
}
