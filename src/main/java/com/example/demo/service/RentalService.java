package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.rentals.RentalRequest;
import com.example.demo.dto.rentals.RentalResponse;
import com.example.demo.entity.Rental;
import com.example.demo.entity.User;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.exception.RentalNotFoundException;
import com.example.demo.repository.RentalRepository;
import com.example.demo.repository.UserRepository;

@Service
public class RentalService {
    
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final RentalPictureStorageService pictureStorageService;

    public RentalService(RentalRepository rentalRepository, UserRepository userRepository, RentalPictureStorageService pictureStorageService) {
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
        this.pictureStorageService = pictureStorageService;
    }

    public void createRental(RentalRequest request, String ownerEmail) {

        // Récupérer l'utilisateur propriétaire du bien à partir de son email
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow(InvalidCredentialsException::new);

        // Transformer RentalRequest en entité Rental pour l'enregistrer en base
        Rental rental = new Rental();
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setPicture(pictureStorageService.store(request.picture()));  // appelle service et retourne l'URL de l'image stockée pour l'enregistrer en base
        rental.setDescription(request.description());
        rental.setOwner(owner);

        rentalRepository.save(rental);

    }

    public void updateRental(Integer rentalId, RentalRequest request, String rentalOwnerEmail) {
        
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(RentalNotFoundException::new);
        
            if (!rental.getOwner().getEmail().equals(rentalOwnerEmail)) {
                throw new ForbiddenException("You are not allowed to update this rental"); 
            }

            rental.setName(request.name());
            rental.setSurface(request.surface());
            rental.setPrice(request.price());
            rental.setDescription(request.description());

            if (request.picture() != null && !request.picture().isEmpty()) {
                rental.setPicture(pictureStorageService.store(request.picture()));
            }

            rentalRepository.save(rental);
    }

    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public RentalResponse getRentalById(Integer rentalId) {
    Rental rental = rentalRepository.findById(rentalId)
        .orElseThrow(RentalNotFoundException::new);

    return toResponse(rental);
}

    private RentalResponse toResponse(Rental savedRental) {
        return new RentalResponse(
            savedRental.getId(),
            savedRental.getName(),
            savedRental.getSurface(),
            savedRental.getPrice(),
            savedRental.getPicture(),
            savedRental.getDescription(),
            savedRental.getOwner().getId(),
            savedRental.getCreatedAt(),
            savedRental.getUpdatedAt()
        );
    }
}
