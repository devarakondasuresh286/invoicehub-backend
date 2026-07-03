package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Generic API message response")
public record ApiMessageResponse(
        @Schema(description = "Response message", example = "User deleted successfully")
        String message
) {
}
