package com.example.demo.exception;

public class PictureStorageException extends RuntimeException {
    public PictureStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
