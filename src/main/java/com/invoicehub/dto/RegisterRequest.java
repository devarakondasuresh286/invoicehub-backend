package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Registration request payload")
public record RegisterRequest(
        @Schema(description = "User full name", example = "Demo User")
        @NotBlank String fullName,
        @Schema(description = "User email address", example = "demo@invoicehub.app")
        @NotBlank @Email String email,
        @Schema(description = "User password", example = "User@123")
        @NotBlank @Size(min = 6, max = 100) String password
) {
}
