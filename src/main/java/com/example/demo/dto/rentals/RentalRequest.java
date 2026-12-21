package com.example.demo.dto.rentals;

import org.springframework.web.multipart.MultipartFile;

public record RentalRequest(
    String name, 
    Double surface, 
    Double price, 
    MultipartFile picture, 
    String description) {
}