package com.example.demo.dto.rentals;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;

public record RentalRequest(
    String name, 
    Double surface, 
    Double price, 
    @Schema(type = "string", format = "binary", description = "Image de la location")
    MultipartFile picture, 
    String description) {
}