package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import com.example.demo.dto.rentals.RentalRequest;
import com.example.demo.dto.rentals.RentalResponse;
import com.example.demo.entity.Rental;
import com.example.demo.entity.User;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.exception.RentalNotFoundException;
import com.example.demo.repository.RentalRepository;
import com.example.demo.repository.UserRepository;

class RentalServiceTest {

    private static final Integer RENTAL_ID = 12;
    private static final String OWNER_EMAIL = "owner@test.com";

    private final RentalRepository rentalRepository = mock(RentalRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final RentalPictureStorageService pictureStorageService =
            mock(RentalPictureStorageService.class);
    private final RentalService rentalService =
            new RentalService(rentalRepository, userRepository, pictureStorageService);

    @Test
    void createRentalBuildsAndSavesRentalForAuthenticatedOwner() {
        User owner = owner();
        MockMultipartFile picture = picture();
        RentalRequest request = request(picture);
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(pictureStorageService.store(picture)).thenReturn("/api/uploads/photo.png");

        rentalService.createRental(request, OWNER_EMAIL);

        ArgumentCaptor<Rental> rentalCaptor = ArgumentCaptor.forClass(Rental.class);
        verify(rentalRepository).save(rentalCaptor.capture());
        Rental savedRental = rentalCaptor.getValue();

        assertEquals("Rental name", savedRental.getName());
        assertEquals(45.0, savedRental.getSurface(), 0.0);
        assertEquals(120.0, savedRental.getPrice(), 0.0);
        assertEquals("/api/uploads/photo.png", savedRental.getPicture());
        assertEquals("Rental description", savedRental.getDescription());
        assertEquals(owner, savedRental.getOwner());
        verify(pictureStorageService).store(picture);
    }

    @Test
    void createRentalDoesNotStoreOrSaveWhenOwnerDoesNotExist() {
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> rentalService.createRental(request(picture()), OWNER_EMAIL));

        verify(pictureStorageService, never()).store(any());
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void updateRentalChangesFieldsAndKeepsExistingPictureWhenNoNewPictureIsSent() {
        User owner = owner();
        Rental rental = rental(owner);
        rental.setPicture("/api/uploads/old.png");
        RentalRequest request = request(null);
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.of(rental));

        rentalService.updateRental(RENTAL_ID, request, OWNER_EMAIL);

        assertEquals("Rental name", rental.getName());
        assertEquals(45.0, rental.getSurface(), 0.0);
        assertEquals(120.0, rental.getPrice(), 0.0);
        assertEquals("Rental description", rental.getDescription());
        assertEquals("/api/uploads/old.png", rental.getPicture());
        verify(rentalRepository).save(rental);
        verify(pictureStorageService, never()).store(any());
    }

    @Test
    void updateRentalStoresReplacementPictureWhenOneIsProvided() {
        Rental rental = rental(owner());
        MockMultipartFile newPicture = picture();
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.of(rental));
        when(pictureStorageService.store(newPicture)).thenReturn("/api/uploads/new.png");

        rentalService.updateRental(RENTAL_ID, request(newPicture), OWNER_EMAIL);

        assertEquals("/api/uploads/new.png", rental.getPicture());
        verify(pictureStorageService).store(newPicture);
        verify(rentalRepository).save(rental);
    }

    @Test
    void updateRentalRejectsUserWhoDoesNotOwnRental() {
        User anotherOwner = owner();
        anotherOwner.setEmail("another-owner@test.com");
        Rental rental = rental(anotherOwner);
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.of(rental));

        assertThrows(
                ForbiddenException.class,
                () -> rentalService.updateRental(RENTAL_ID, request(picture()), OWNER_EMAIL));

        verify(rentalRepository, never()).save(any(Rental.class));
        verify(pictureStorageService, never()).store(any());
    }

    @Test
    void updateRentalRejectsUnknownRental() {
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.empty());

        assertThrows(
                RentalNotFoundException.class,
                () -> rentalService.updateRental(RENTAL_ID, request(null), OWNER_EMAIL));

        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void getAllRentalsMapsEntitiesToResponses() {
        Rental rental = rental(owner());
        when(rentalRepository.findAll()).thenReturn(List.of(rental));

        List<RentalResponse> responses = rentalService.getAllRentals();

        assertEquals(1, responses.size());
        assertEquals(RENTAL_ID, responses.get(0).id());
        assertEquals("Rental name", responses.get(0).name());
        assertEquals(Integer.valueOf(8), responses.get(0).ownerId());
    }

    @Test
    void getRentalByIdReturnsResponseForExistingRental() {
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.of(rental(owner())));

        RentalResponse response = rentalService.getRentalById(RENTAL_ID);

        assertEquals(RENTAL_ID, response.id());
        assertEquals("Rental name", response.name());
        assertEquals(Integer.valueOf(8), response.ownerId());
    }

    @Test
    void getRentalByIdRejectsUnknownRental() {
        when(rentalRepository.findById(RENTAL_ID)).thenReturn(Optional.empty());

        assertThrows(
                RentalNotFoundException.class,
                () -> rentalService.getRentalById(RENTAL_ID));
    }

    private User owner() {
        User owner = new User();
        owner.setId(8);
        owner.setEmail(OWNER_EMAIL);
        owner.setName("Owner");
        return owner;
    }

    private Rental rental(User owner) {
        Rental rental = new Rental();
        rental.setId(RENTAL_ID);
        rental.setName("Rental name");
        rental.setSurface(45.0);
        rental.setPrice(120.0);
        rental.setPicture("/api/uploads/photo.png");
        rental.setDescription("Rental description");
        rental.setOwner(owner);
        return rental;
    }

    private RentalRequest request(MockMultipartFile picture) {
        return new RentalRequest(
                "Rental name",
                45.0,
                120.0,
                picture,
                "Rental description");
    }

    private MockMultipartFile picture() {
        return new MockMultipartFile(
                "picture",
                "photo.png",
                "image/png",
                new byte[] { 1, 2, 3 });
    }
}
