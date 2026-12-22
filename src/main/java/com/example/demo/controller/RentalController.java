package com.example.demo.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.dto.ErrorResponse;
import com.example.demo.dto.SuccessResponse;
import com.example.demo.dto.rentals.RentalRequest;
import com.example.demo.dto.rentals.RentalResponse;
import com.example.demo.dto.rentals.RentalsResponse;
import com.example.demo.service.RentalService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/api/rentals")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Rentals", description = "Gestion des locations")
public class RentalController {

    private final RentalService rentalService;
    
    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }


    /**
     * Crée une location appartenant à un utilisateur authentifié.
     * 
     * @param request les champs du formulaire et l'image de la location
     * @param authentication l'identité de l'utilisateur connecté
     * @return une réponse confirmant la création
     */
    @Operation(
        summary = "Créer une location",
        description = "Crée une location avec une image envoyée en multipart/form-data."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Location créée",
        content = @Content(schema = @Schema(implementation = SuccessResponse.class))
    )
    @ApiResponse(
        responseCode = "400",
        description = "Données ou image invalides",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide")
    @ApiResponse(
        responseCode = "413",
        description = "Fichier trop volumineux",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
        responseCode = "500",
        description = "Erreur interne lors de l'enregistrement"
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse> createRental(@ModelAttribute RentalRequest request, Authentication authentication) {
        rentalService.createRental(request, authentication.getName());

        return ResponseEntity.ok(new SuccessResponse("Rental created !"));
    }


    /**
     * Met à jour une location appartenant à l'utilisateur authentifié.
     * 
     * @param id l'identifiant de la location à modifier
     * @param request les nouvelles valeurs du formulaire et, éventuellement, une image
     * @param authentication l'identité de l'utilisateur connecté
     * @return une réponse confirmant la mise à jour
     */
    @Operation(
        summary = "Modifier une location",
        description = "Modifie une location appartenant à l'utilisateur connecté. L'image est facultative."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Location modifiée",
        content = @Content(schema = @Schema(implementation = SuccessResponse.class))
    )
    @ApiResponse(
        responseCode = "400",
        description = "Données ou image invalides",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide")
    @ApiResponse(
        responseCode = "403",
        description = "L'utilisateur n'est pas propriétaire de cette location",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
        responseCode = "404",
        description = "Location introuvable",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
        responseCode = "413",
        description = "Fichier trop volumineux",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    @PutMapping(
        path = "/{id}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<SuccessResponse> updateRental(
            @Parameter(description = "Identifiant de la location") @PathVariable Integer id,
            @ModelAttribute RentalRequest request,
            Authentication authentication) {
        rentalService.updateRental(id, request, authentication.getName());
        
        return ResponseEntity.ok(new SuccessResponse("Rental updated !"));
    }


    /**
     * Renvoie la liste des locations enregistrées.
     * 
     * @return la liste des locations
     */
    @Operation(summary = "Lister les locations")
    @ApiResponse(
        responseCode = "200",
        description = "Liste des locations",
        content = @Content(
            array = @ArraySchema(
                schema = @Schema(implementation = RentalResponse.class)))
    )
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide")
    @GetMapping
    public ResponseEntity<RentalsResponse> getAllRentals() {
        List<RentalResponse> rentals = rentalService.getAllRentals();
        return ResponseEntity.ok(new RentalsResponse(rentals));
    }
    

    /**
     * Renvoie les détails d'une location à partir de son identifiant.
     * 
     * @param id l'identifiant de la location recherchée
     * @return les détails de la location
     */
    @Operation(summary = "Consulter une location")
    @ApiResponse(
        responseCode = "200",
        description = "Location trouvée",
        content = @Content(schema = @Schema(implementation = RentalResponse.class))
    )
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide")
    @ApiResponse(
        responseCode = "404",
        description = "Location introuvable",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> getRentalById(
            @Parameter(description = "Identifiant de la location") @PathVariable Integer id) {
        RentalResponse rental = rentalService.getRentalById(id);
        return ResponseEntity.ok(rental);
    }
    
}

    

