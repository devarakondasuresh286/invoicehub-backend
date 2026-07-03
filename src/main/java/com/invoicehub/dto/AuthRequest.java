package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login request payload")
public record AuthRequest(
        @Schema(description = "User email address", example = "demo@invoicehub.app")
        @NotBlank @Email String email,
        @Schema(description = "User password", example = "User@123")
        @NotBlank String password
) {
}
