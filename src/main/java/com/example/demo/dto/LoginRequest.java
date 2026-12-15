package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "anna@test.com") String email,
        @Schema(example = "motdepasse123") String password) {
}
