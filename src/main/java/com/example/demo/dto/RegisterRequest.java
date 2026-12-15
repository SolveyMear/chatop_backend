package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest( 
    @Schema(example = "anna@test.com") @NotBlank @Email String email,
    @Schema(example = "Anna") @NotBlank String name,
    @Schema(example = "motdepasse123") @NotBlank String password) {
    }
