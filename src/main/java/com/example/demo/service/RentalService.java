package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.rentals.RentalRequest;
// import com.example.demo.dto.rentals.RentalResponse;
import com.example.demo.entity.Rental;
import com.example.demo.entity.User;
import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.repository.RentalRepository;
import com.example.demo.repository.UserRepository;

@Service
public class RentalService {
    
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public RentalService(RentalRepository rentalRepository, UserRepository userRepository) {
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    public void createRental(RentalRequest request, String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail).orElseThrow(InvalidCredentialsException::new);

        // Transformer RentalRequest en Rental
        Rental rental = new Rental();
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setPicture(request.picture());
        rental.setDescription(request.description());
        rental.setOwner(owner);

        rentalRepository.save(rental);

}

    public void updateRental(Integer rentalId, RentalRequest request, String rentalOwnerEmail) {
        
        throw new UnsupportedOperationException("Unimplemented method 'updateRental'");
    }

    // private RentalResponse toResponse(Rental savedRental) {
    //     return new RentalResponse(
    //         savedRental.getId(),
    //         savedRental.getName(),
    //         savedRental.getSurface(),
    //         savedRental.getPrice(),
    //         savedRental.getPicture(),
    //         savedRental.getDescription(),
    //         savedRental.getOwner().getId(),
    //         savedRental.getCreatedAt(),
    //         savedRental.getUpdatedAt()
    //     );
    // }
}
