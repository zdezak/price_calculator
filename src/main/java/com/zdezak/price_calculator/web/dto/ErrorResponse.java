package com.zdezak.price_calculator.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard error response")
public record ErrorResponse(
        @Schema(description = "Error message", example = "Model not found") String error) {
}
