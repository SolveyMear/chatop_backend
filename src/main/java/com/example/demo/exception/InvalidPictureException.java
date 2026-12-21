package com.example.demo.exception;

public class InvalidPictureException extends RuntimeException {
    public InvalidPictureException(String message) {
        super(message);
    }
}
