package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SuccessResponse;
import com.example.demo.dto.ErrorResponse;
import com.example.demo.dto.messages.MessageRequest;
import com.example.demo.service.MessageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/messages")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Messages", description = "Envoi de messages à propos des locations")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Enregistre un message envoyé par l'utilisateur authentifié au sujet d'une location.
     * 
     * @param request L'identifiant de la location, et le texte du message
     * @param authentication l'identité de l'utilisateur connecté, utilisée comme auteur
     * @return une réponse confirmant l'enregistrement du message
     */
    @Operation(
        summary = "Envoyer un message",
        description = "Enregistre un message concernant une location. L'auteur est l'utilisateur authentifié."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Message envoyé",
        content = @Content(schema = @Schema(implementation = SuccessResponse.class))
    )
    @ApiResponse(
        responseCode = "400",
        description = "Données du message invalides",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide")
    @ApiResponse(
        responseCode = "404",
        description = "Utilisateur ou location introuvable",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    @PostMapping
    public ResponseEntity<SuccessResponse> createMessage(@Valid 
        @RequestBody MessageRequest request, Authentication authentication) {

        messageService.createMessage(request, authentication.getName()
    );
    
        return ResponseEntity.ok(new SuccessResponse("Message send with success"));
    }
}
