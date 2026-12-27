package com.jibmeak.utilisateur.service;

import com.jibmeak.authentication.service.KeycloakAdminService;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final KeycloakAdminService keycloakAdminService;

    public ClientService(ClientRepository clientRepository, KeycloakAdminService keycloakAdminService) {
        this.clientRepository = clientRepository;
        this.keycloakAdminService = keycloakAdminService;
    }

    @Transactional
    public void banClient(Long clientId) {

        Client client = clientRepository.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client introuvable."));

        if ("BANNI".equalsIgnoreCase(client.getStatut())) {
            return;
        }

        keycloakAdminService.disableUser(client.getKeycloakId());

        client.setStatut("BANNI");
        clientRepository.save(client);
    }

    @Transactional
    public void unbanClient(Long clientId) {

        Client client = clientRepository.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client introuvable."));

        if ("ACTIF".equalsIgnoreCase(client.getStatut())) {
            return;
        }

        keycloakAdminService.enableUser(client.getKeycloakId());

        client.setStatut("ACTIF");
        clientRepository.save(client);
    }
}
