package com.example.demo.dto.rentals;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RentalResponse (
    Integer id, 
    String name, 
    Double surface, 
    Double price, 
    String picture, 
    String description, 
    @JsonProperty("owner_id") Integer ownerId,
    @JsonProperty("created_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime createdAt,
    @JsonProperty("updated_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime updatedAt ) {}