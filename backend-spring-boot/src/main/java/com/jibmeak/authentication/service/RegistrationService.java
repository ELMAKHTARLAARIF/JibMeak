package com.jibmeak.authentication.service;

import com.jibmeak.authentication.dto.RegisterRequest;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.repository.ClientRepository;
import com.jibmeak.utilisateur.repository.ConducteurRepository;
import com.jibmeak.utilisateur.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final KeycloakAdminService keycloakAdminService;
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final ConducteurRepository conducteurRepository;

    public RegistrationService(KeycloakAdminService keycloakAdminService, UtilisateurRepository utilisateurRepository, ClientRepository clientRepository, ConducteurRepository conducteurRepository) {
        this.keycloakAdminService = keycloakAdminService;
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.conducteurRepository = conducteurRepository;
    }

    @Transactional
    public Object register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String typeCompte = request.getTypeCompte().trim().toUpperCase();

        if (!typeCompte.equals("CLIENT") && !typeCompte.equals("CONDUCTEUR")) {
            throw new IllegalArgumentException("Type de compte invalide.");
        }

        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }

        if (typeCompte.equals("CONDUCTEUR")) {
            validateConducteur(request);
        }

        request.setEmail(email);

        String keycloakId = keycloakAdminService.createUser(request);

        try {
            if (typeCompte.equals("CLIENT")) {
                Client client = new Client();

                client.setNomComplet(request.getNomComplet().trim());
                client.setEmail(email);
                client.setTelephone(request.getTelephone());
                client.setKeycloakId(keycloakId);
                client.setStatut("ACTIF");
                client.setEmailVerifie(true);
                client.setNombreReservations(0);

                return clientRepository.save(client);
            }

            Conducteur conducteur = new Conducteur();

            conducteur.setNomComplet(request.getNomComplet().trim());
            conducteur.setEmail(email);
            conducteur.setTelephone(request.getTelephone());
            conducteur.setKeycloakId(keycloakId);
            conducteur.setStatut("ACTIF");
            conducteur.setEmailVerifie(true);

            conducteur.setStatutVerification("EN_ATTENTE");
            conducteur.setPieceIdentiteUrl(request.getPieceIdentiteUrl());
            conducteur.setPermisUrl(request.getPermisUrl());
            conducteur.setVehiculeMarque(request.getVehiculeMarque());
            conducteur.setVehiculeModele(request.getVehiculeModele());
            conducteur.setPlaque(request.getPlaque());
            conducteur.setCapaciteMaxKg(request.getCapaciteMaxKg().doubleValue());

            return conducteurRepository.save(conducteur);

        } catch (RuntimeException exception) {
            keycloakAdminService.deleteUser(keycloakId);
            throw exception;
        }
    }

    private void validateConducteur(RegisterRequest request) {
        if (isBlank(request.getPieceIdentiteUrl()) || isBlank(request.getPermisUrl()) || isBlank(request.getVehiculeMarque()) || isBlank(request.getVehiculeModele()) || isBlank(request.getPlaque()) || request.getCapaciteMaxKg() == null || request.getCapaciteMaxKg() <= 0) {

            throw new IllegalArgumentException("Tous les champs obligatoires du conducteur " + "doivent être renseignés.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
