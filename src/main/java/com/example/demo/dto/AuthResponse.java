package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponse(
            @Schema(description = "Token JWT à envoyer dans l'en-tête Authorization") String token) {   
}
