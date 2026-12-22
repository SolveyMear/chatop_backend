package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.ErrorResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Inscription et connexion")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    /**
     * Crée un compte utilisateur et renvoie un JWT.
     * 
     * @param request les info d'inscription à valider
     * @return la réponse contenant le JWT
     */
    @Operation(summary = "Créer un compte",
               description = "Crée un utilisateur et renvoie un token JWT.")
    @ApiResponse(responseCode = "200", description = "Compte créé, token renvoyé")
    @ApiResponse(responseCode = "400",
                 description = "Champ manquant ou email déjà utilisé",
                 content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }


    /**
     * Vérifife les identifiants et renvoie un JWT en cas de succès.
     * 
     * @param request l'email et le mdp
     * @return la réponse contenant le JWT
    */
    @Operation(summary = "Se connecter",
               description = "Vérifie l'email et le mot de passe, renvoie un token JWT.")
    @ApiResponse(responseCode = "200", description = "Connexion réussie, token renvoyé")
    @ApiResponse(responseCode = "401",
                 description = "Identifiants incorrects",
                 content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }


    /**
     * Renvoie les informations du compte correspondant à l'utilisateur connecté.
     * 
     * @param authentication l'identité de l'utilisateur établie par Spring Security
     * @return les informations publiques de l'utilisateur connecté
     */
    @Operation(summary = "Utilisateur connecté", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Informations de l'utilisateur")
    @ApiResponse(responseCode = "401", description = "Token absent ou invalide", content = @Content)
    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }
}
