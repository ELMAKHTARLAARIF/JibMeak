
package com.jibmeak.authentication.service;

import com.jibmeak.authentication.config.KeycloakProperties;
import com.jibmeak.authentication.dto.LoginRequest;
import com.jibmeak.utilisateur.entity.Utilisateur;
import com.jibmeak.utilisateur.repository.UtilisateurRepository;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
public class LoginService {

    private final KeycloakProperties properties;
    private final UtilisateurRepository utilisateurRepository;
    private final RestClient restClient;

    public LoginService(
            KeycloakProperties properties,
            UtilisateurRepository utilisateurRepository
    ) {
        this.properties = properties;
        this.utilisateurRepository = utilisateurRepository;
        this.restClient = RestClient.builder().build();
    }

    public Authentication authenticate(LoginRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "password");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("username", request.getEmail().trim().toLowerCase());
        form.add("password", request.getPassword());

        try {
            Map<?, ?> response = restClient.post()
                    .uri(properties.getTokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);

            if (response == null || response.get("access_token") == null) {
                throw new BadCredentialsException(
                        "Adresse e-mail ou mot de passe incorrect."
                );
            }

            String accessToken = response.get("access_token").toString();

            Map<?, ?> claims = decodeJwtPayload(accessToken);

            String keycloakId = claims.get("sub").toString();

            Utilisateur utilisateur = utilisateurRepository
                    .findByKeycloakId(keycloakId)
                    .orElseThrow(() -> new BadCredentialsException(
                            "Aucun profil JibMeak associé à ce compte."
                    ));

            if ("BANNI".equalsIgnoreCase(utilisateur.getStatut())) {
                throw new BadCredentialsException(
                        "Votre compte est désactivé. Contactez l'administration."
                );
            }

            Collection<SimpleGrantedAuthority> authorities =
                    extractAuthorities(claims);

            return new UsernamePasswordAuthenticationToken(
                    keycloakId,
                    null,
                    authorities
            );

        } catch (RestClientResponseException exception) {
            throw new BadCredentialsException(
                    "Adresse e-mail ou mot de passe incorrect."
            );
        }
    }

    private Map<?, ?> decodeJwtPayload(String token) {
        try {
            String[] parts = token.split("\\.");

            if (parts.length != 3) {
                throw new IllegalArgumentException("JWT invalide.");
            }

            byte[] decoded = java.util.Base64.getUrlDecoder()
                    .decode(parts[1]);

            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(decoded, Map.class);

        } catch (Exception exception) {
            throw new BadCredentialsException(
                    "Impossible de lire le jeton Keycloak."
            );
        }
    }

    private Collection<SimpleGrantedAuthority> extractAuthorities(
            Map<?, ?> claims
    ) {
        Object realmAccessObject = claims.get("realm_access");

        if (!(realmAccessObject instanceof Map<?, ?> realmAccess)) {
            throw new BadCredentialsException(
                    "Aucun rôle associé à ce compte."
            );
        }

        Object rolesObject = realmAccess.get("roles");

        if (!(rolesObject instanceof List<?> roles)) {
            throw new BadCredentialsException(
                    "Aucun rôle associé à ce compte."
            );
        }

        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
