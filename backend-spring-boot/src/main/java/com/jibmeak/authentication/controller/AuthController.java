
package com.jibmeak.authentication.controller;

import com.jibmeak.authentication.dto.AuthResponse;
import com.jibmeak.authentication.dto.RegisterRequest;
import com.jibmeak.authentication.mapper.UtilisateurMapper;
import com.jibmeak.authentication.service.RegistrationService;
import com.jibmeak.utilisateur.entity.Utilisateur;
import com.jibmeak.utilisateur.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurMapper utilisateurMapper;

    public AuthController(
            RegistrationService registrationService,
            UtilisateurRepository utilisateurRepository,
            UtilisateurMapper utilisateurMapper
    ) {
        this.registrationService = registrationService;
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurMapper = utilisateurMapper;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        Utilisateur utilisateur = registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utilisateurMapper.toAuthResponse(utilisateur));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> currentUser(
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByKeycloakId(authentication.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "Profil utilisateur introuvable."
                ));

        if ("BANNI".equalsIgnoreCase(utilisateur.getStatut())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                utilisateurMapper.toAuthResponse(utilisateur)
        );
    }
}
