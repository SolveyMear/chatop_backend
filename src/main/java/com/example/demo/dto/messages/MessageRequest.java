package com.example.demo.dto.messages;

import java.time.LocalDateTime;

import com.example.demo.entity.Message;
import com.example.demo.entity.Rental;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record MessageResponse(
    Rental rental,
    String message,
    User user,
) {
}