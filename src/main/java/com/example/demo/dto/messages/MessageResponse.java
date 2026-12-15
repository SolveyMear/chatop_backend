package com.example.demo.dto.messages;

import java.time.LocalDateTime;

import com.example.demo.entity.Message;
import com.example.demo.entity.Rental;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record MessageResponse(
    Integer id,
    Rental rental,
    String message,
    @JsonProperty("owner_id") Integer ownerId,
    @JsonProperty("created_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime createdAt,
    @JsonProperty("updated_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime updatedAt 
) {
}