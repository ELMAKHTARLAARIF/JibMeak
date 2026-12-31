
package com.jibmeak.authentication.service;

import com.jibmeak.authentication.dto.RegisterRequest;
import com.jibmeak.authentication.mapper.RegistrationMapper;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.entity.Utilisateur;
import com.jibmeak.utilisateur.repository.ClientRepository;
import com.jibmeak.utilisateur.repository.ConducteurRepository;
import com.jibmeak.utilisateur.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class RegistrationService {

    private final KeycloakAdminService keycloakAdminService;
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final ConducteurRepository conducteurRepository;
    private final RegistrationMapper registrationMapper;

    public RegistrationService(KeycloakAdminService keycloakAdminService, UtilisateurRepository utilisateurRepository, ClientRepository clientRepository, ConducteurRepository conducteurRepository, RegistrationMapper registrationMapper) {
        this.keycloakAdminService = keycloakAdminService;
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.conducteurRepository = conducteurRepository;
        this.registrationMapper = registrationMapper;
    }

    @Transactional
    public Utilisateur register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        String typeCompte = request.getTypeCompte().trim().toUpperCase(Locale.ROOT);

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
        request.setTypeCompte(typeCompte);

        String keycloakId = keycloakAdminService.createUser(request);

        try {
            if (typeCompte.equals("CLIENT")) {

                Client client = registrationMapper.toClient(request, email, keycloakId);

                return clientRepository.save(client);
            }

            Conducteur conducteur = registrationMapper.toConducteur(request, email, keycloakId);

            return conducteurRepository.save(conducteur);

        } catch (RuntimeException exception) {

            try {
                keycloakAdminService.deleteUser(keycloakId);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    private void validateConducteur(RegisterRequest request) {

        if (isBlank(request.getPieceIdentiteUrl()) || isBlank(request.getPermisUrl()) || isBlank(request.getVehiculeMarque()) || isBlank(request.getVehiculeModele()) || isBlank(request.getPlaque()) || request.getCapaciteMaxKg() == null || request.getCapaciteMaxKg() <= 0) {

            throw new IllegalArgumentException("Tous les champs obligatoires du conducteur doivent être renseignés.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
