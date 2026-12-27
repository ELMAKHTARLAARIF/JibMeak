package com.jibmeak.authentication.controller;

import com.jibmeak.authentication.dto.AuthResponse;
import com.jibmeak.authentication.dto.LoginRequest;
import com.jibmeak.authentication.dto.RegisterRequest;
import com.jibmeak.authentication.service.LoginService;
import com.jibmeak.authentication.service.RegistrationService;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.entity.Utilisateur;
import com.jibmeak.utilisateur.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final LoginService loginService;
    private final RegistrationService registrationService;
    private final UtilisateurRepository utilisateurRepository;
    private final HttpSessionSecurityContextRepository securityContextRepository;

    public AuthController(
            LoginService loginService,
            RegistrationService registrationService,
            UtilisateurRepository utilisateurRepository,
            HttpSessionSecurityContextRepository securityContextRepository
    ) {
        this.loginService = loginService;
        this.registrationService = registrationService;
        this.utilisateurRepository = utilisateurRepository;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        Utilisateur utilisateur =
                (Utilisateur) registrationService.register(request);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(request.getEmail());
        loginRequest.setPassword(request.getPassword());

        Authentication authentication =
                loginService.authenticate(loginRequest);

        saveAuthentication(authentication, httpRequest, httpResponse);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toAuthResponse(utilisateur, authentication));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        Authentication authentication = loginService.authenticate(request);

        saveAuthentication(authentication, httpRequest, httpResponse);

        Utilisateur utilisateur = utilisateurRepository
                .findByKeycloakId(authentication.getName())
                .orElseThrow(() -> new AuthenticationServiceException(
                        "Profil utilisateur introuvable."
                ));

        return ResponseEntity.ok(
                toAuthResponse(utilisateur, authentication)
        );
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
                .orElseThrow(() -> new AuthenticationServiceException(
                        "Profil utilisateur introuvable."
                ));

        return ResponseEntity.ok(
                toAuthResponse(utilisateur, authentication)
        );
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok(Map.of(
                "token", csrfToken.getToken(),
                "headerName", csrfToken.getHeaderName()
        ));
    }

    private void saveAuthentication(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                request,
                response
        );
    }

    private AuthResponse toAuthResponse(
            Utilisateur utilisateur,
            Authentication authentication
    ) {
        String typeCompte = "UTILISATEUR";
        String statutVerification = null;

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            typeCompte = "ADMIN";
        } else if (utilisateur instanceof Conducteur conducteur) {
            typeCompte = "CONDUCTEUR";
            statutVerification = conducteur.getStatutVerification();
        } else if (utilisateur instanceof Client) {
            typeCompte = "CLIENT";
        }

        return new AuthResponse(
                utilisateur.getId(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail(),
                typeCompte,
                utilisateur.getStatut(),
                statutVerification
        );
    }
}
