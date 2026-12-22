package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.example.demo.dto.rentals.RentalRequest;
import com.example.demo.dto.SuccessResponse;
import com.example.demo.service.RentalService;

@ExtendWith(MockitoExtension.class)
class RentalControllerTest {

    @Mock
    private RentalService rentalService;

    @InjectMocks
    private RentalController rentalController;

    @Test
    void updateRentalReturnsSuccessResponse() {

        // Arrange
        Integer rentalId = 1;
        String username = "user@test.com";

        RentalRequest request = new RentalRequest(username, null, null, null, username);

        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn(username);

        // Act
        ResponseEntity<SuccessResponse> response =
                rentalController.updateRental(rentalId, request, authentication);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Rental updated !", response.getBody().message());

        verify(rentalService).updateRental(rentalId, request, username);
    }
}