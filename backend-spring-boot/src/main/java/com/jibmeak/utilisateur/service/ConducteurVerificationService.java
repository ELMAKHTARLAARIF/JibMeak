
package com.jibmeak.utilisateur.service;

import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.entity.statut.StatutVerification;
import com.jibmeak.utilisateur.repository.ConducteurRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ConducteurVerificationService {

    private final ConducteurRepository conducteurRepository;

    public ConducteurVerificationService(
            ConducteurRepository conducteurRepository
    ) {
        this.conducteurRepository = conducteurRepository;
    }

    @Transactional
    public Conducteur verifierConducteur(Long conducteurId) {
        Conducteur conducteur = conducteurRepository.findById(conducteurId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Conducteur introuvable."
                ));

        conducteur.setStatutVerification(StatutVerification.VERIFIE);

        return conducteurRepository.save(conducteur);
    }

    @Transactional
    public Conducteur refuserConducteur(Long conducteurId) {
        Conducteur conducteur = conducteurRepository.findById(conducteurId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Conducteur introuvable."
                ));

        conducteur.setStatutVerification(StatutVerification.REJETE);

        return conducteurRepository.save(conducteur);
    }
}
