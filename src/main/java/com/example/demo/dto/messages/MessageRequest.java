package com.example.demo.dto.messages;

import com.example.demo.entity.Rental;
import com.example.demo.entity.User;

public record MessageRequest(
    Rental rental,
    String message,
    User user
) {
}