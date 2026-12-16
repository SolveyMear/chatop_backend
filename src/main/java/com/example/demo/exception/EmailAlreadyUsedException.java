package com.example.demo.exception;

public class EmailAlreadyUsedException extends RuntimeException {
    public EmailAlreadyUsedException() {
        super("email already used");
    }
}

// TODO: remove custom message later