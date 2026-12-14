package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "anna@test.com") @NotBlank String email,
        @Schema(example = "motdepasse123") @NotBlank String password) {
}
