package com.example.demo.dto.rentals;

public record RentalRequest(
    String name, 
    Double surface, 
    Double price, 
    String picture, 
    String description) {
}