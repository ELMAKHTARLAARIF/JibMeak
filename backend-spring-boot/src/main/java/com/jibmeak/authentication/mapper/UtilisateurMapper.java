package com.jibmeak.authentication.mapper;

import com.jibmeak.authentication.dto.AuthResponse;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.entity.Conducteur;
import com.jibmeak.utilisateur.entity.Utilisateur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UtilisateurMapper {

    @Mapping(target = "typeCompte", expression = "java(resolveTypeCompte(utilisateur))")
    @Mapping(target = "statutVerification", expression = "java(resolveStatutVerification(utilisateur))")
    AuthResponse toAuthResponse(Utilisateur utilisateur);

    default String resolveTypeCompte(Utilisateur utilisateur) {
        if (utilisateur instanceof Conducteur) {
            return "CONDUCTEUR";
        }

        if (utilisateur instanceof Client) {
            return "CLIENT";
        }

        return "UTILISATEUR";
    }

    default String resolveStatutVerification(Utilisateur utilisateur) {
        if (utilisateur instanceof Conducteur conducteur && conducteur.getStatutVerification() != null) {
            return conducteur.getStatutVerification().name();
        }

        return null;
    }
}
