package com.jibmeak.authentication.service;

import com.jibmeak.authentication.config.KeycloakProperties;
import com.jibmeak.authentication.dto.RegisterRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class KeycloakAdminService {

    private final KeycloakProperties properties;
    private final RestClient restClient;

    public KeycloakAdminService(KeycloakProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().build();
    }

    public String getAdminAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());

        Map<?, ?> response = restClient.post().uri(properties.getTokenUri()).contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Map.class);

        if (response == null || response.get("access_token") == null) {
            throw new IllegalStateException("Impossible d'obtenir le jeton administrateur Keycloak.");
        }

        return response.get("access_token").toString();
    }

    public String createUser(RegisterRequest request) {
        String roleName = request.getTypeCompte().trim().toUpperCase();

        if (!List.of("CLIENT", "CONDUCTEUR").contains(roleName)) {
            throw new IllegalArgumentException("Type de compte invalide. Choisissez CLIENT ou CONDUCTEUR.");
        }

        String token = getAdminAccessToken();
        String[] names = splitFullName(request.getNomComplet());

        Map<String, Object> user = Map.of("username", request.getEmail().trim().toLowerCase(), "email", request.getEmail().trim().toLowerCase(), "firstName", names[0], "lastName", names[1], "enabled", true, "emailVerified", true, "requiredActions", List.of());

        var response = restClient.post().uri(properties.getAdminUsersUri()).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON).body(user).retrieve().toBodilessEntity();

        String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);

        if (location == null || location.isBlank()) {
            throw new IllegalStateException("Identifiant Keycloak introuvable après création.");
        }

        String keycloakId = location.substring(location.lastIndexOf('/') + 1);

        try {
            setPermanentPassword(keycloakId, request.getPassword(), token);
            assignRealmRole(keycloakId, roleName, token);
            return keycloakId;
        } catch (RuntimeException exception) {
            deleteUser(keycloakId);
            throw exception;
        }
    }

    private String[] splitFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Le nom complet est obligatoire.");
        }

        String[] names = fullName.trim().split("\\s+", 2);

        if (names.length < 2) {
            throw new IllegalArgumentException("Veuillez saisir votre prénom et votre nom.");
        }

        return names;
    }

    private void setPermanentPassword(String keycloakId, String password, String token) {
        String url = properties.getServerUrl() + "/admin/realms/" + properties.getRealm() + "/users/" + keycloakId + "/reset-password";

        Map<String, Object> credential = Map.of("type", "password", "value", password, "temporary", false);

        restClient.put().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON).body(credential).retrieve().toBodilessEntity();
    }

    private void assignRealmRole(String keycloakId, String roleName, String token) {
        String roleUrl = properties.getServerUrl() + "/admin/realms/" + properties.getRealm() + "/roles/" + roleName;

        Map<?, ?> role = restClient.get().uri(roleUrl).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).retrieve().body(Map.class);

        if (role == null) {
            throw new IllegalStateException("Le rôle Keycloak " + roleName + " n'existe pas.");
        }

        String mappingUrl = properties.getServerUrl() + "/admin/realms/" + properties.getRealm() + "/users/" + keycloakId + "/role-mappings/realm";

        restClient.post().uri(mappingUrl).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON).body(List.of(role)).retrieve().toBodilessEntity();
    }

    public void disableUser(String keycloakId) {
        updateUserEnabledStatus(keycloakId, false);
    }

    public void enableUser(String keycloakId) {
        updateUserEnabledStatus(keycloakId, true);
    }

    private void updateUserEnabledStatus(String keycloakId, boolean enabled) {
        String token = getAdminAccessToken();

        String url = properties.getServerUrl() + "/admin/realms/" + properties.getRealm() + "/users/" + keycloakId;

        Map<String, Object> userUpdate = Map.of("enabled", enabled);

        restClient.put().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON).body(userUpdate).retrieve().toBodilessEntity();
    }

    public void deleteUser(String keycloakId) {
        String token = getAdminAccessToken();

        restClient.delete().uri(properties.getAdminUsersUri() + "/" + keycloakId).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).retrieve().toBodilessEntity();
    }
}
