package com.example.demo.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SuccessResponse;
import com.example.demo.dto.rentals.RentalRequest;
import com.example.demo.service.RentalService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;
    
    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse> createRental(@ModelAttribute RentalRequest request, Authentication authentication) {

        rentalService.createRental(request, authentication.getName());
        return ResponseEntity.ok(new SuccessResponse("Rental created !"));
    }

    @PostMapping("/:id")
    public ResponseEntity<SuccessResponse> updateRental(@RequestBody RentalRequest request, Authentication authentication) {
        rentalService.updateRental(null, request, authentication.getName());
        
        return ResponseEntity.ok(new SuccessResponse("Rental updated !"));
    }
    

}
