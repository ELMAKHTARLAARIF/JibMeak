
package com.jibmeak.utilisateur.controller;

import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.entity.statut.StatutVerification;
import com.jibmeak.utilisateur.repository.ConducteurRepository;
import com.jibmeak.utilisateur.service.ConducteurVerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/conducteurs")
public class AdminConducteurController {

    private final ConducteurRepository conducteurRepository;
    private final ConducteurVerificationService verificationService;

    public AdminConducteurController(
            ConducteurRepository conducteurRepository,
            ConducteurVerificationService verificationService
    ) {
        this.conducteurRepository = conducteurRepository;
        this.verificationService = verificationService;
    }

    @GetMapping("/en-attente")
    public ResponseEntity<List<Conducteur>> conducteursEnAttente() {
        return ResponseEntity.ok(
                conducteurRepository.findByStatutVerification(StatutVerification.EN_ATTENTE.name())
        );
    }

    @PutMapping("/{id}/verifier")
    public ResponseEntity<Conducteur> verifier(@PathVariable Long id) {
        return ResponseEntity.ok(
                verificationService.verifierConducteur(id)
        );
    }

    @PutMapping("/{id}/refuser")
    public ResponseEntity<Conducteur> refuser(@PathVariable Long id) {
        return ResponseEntity.ok(
                verificationService.refuserConducteur(id)
        );
    }
}
