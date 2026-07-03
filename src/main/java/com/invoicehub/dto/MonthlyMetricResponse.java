package com.invoicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Monthly chart metric")
public record MonthlyMetricResponse(
        @Schema(description = "Metric month", example = "2026-06")
        String month,
        @Schema(description = "Metric value", example = "1500")
        Double value
) {
}
