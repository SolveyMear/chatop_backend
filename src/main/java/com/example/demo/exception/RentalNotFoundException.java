package com.example.demo.exception;

public class RentalNotFoundException extends RuntimeException {
    public RentalNotFoundException() {
        super("Rental not found");
    }
}
