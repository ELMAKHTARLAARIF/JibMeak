
package com.jibmeak.authentication.dto;

public record AuthResponse(
        Long id,
        String nomComplet,
        String email,
        String typeCompte,
        String statut,
        String statutVerification
) {
}
