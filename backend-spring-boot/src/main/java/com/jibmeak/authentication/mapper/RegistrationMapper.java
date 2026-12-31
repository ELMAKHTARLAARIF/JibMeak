package com.jibmeak.authentication.mapper;

import com.jibmeak.authentication.dto.RegisterRequest;
import com.jibmeak.utilisateur.entity.Client;
import com.jibmeak.utilisateur.entity.Conducteur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegistrationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keycloakId", source = "keycloakId")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "nomComplet", source = "request.nomComplet")
    @Mapping(target = "telephone", source = "request.telephone")
    @Mapping(target = "statut", constant = "ACTIF")
    @Mapping(target = "emailVerifie", constant = "false")
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "nombreReservations", constant = "0")
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "colisRecus", ignore = true)
    Client toClient(RegisterRequest request, String email, String keycloakId);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keycloakId", source = "keycloakId")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "nomComplet", source = "request.nomComplet")
    @Mapping(target = "telephone", source = "request.telephone")
    @Mapping(target = "statut", constant = "ACTIF")
    @Mapping(target = "emailVerifie", constant = "false")
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "statutVerification", constant = "EN_ATTENTE")
    @Mapping(target = "noteMoyenne", ignore = true)
    @Mapping(target = "totalGains", ignore = true)
    @Mapping(target = "trajets", ignore = true)
    @Mapping(target = "pieceIdentiteUrl", source = "request.pieceIdentiteUrl")
    @Mapping(target = "permisUrl", source = "request.permisUrl")
    @Mapping(target = "vehiculeMarque", source = "request.vehiculeMarque")
    @Mapping(target = "vehiculeModele", source = "request.vehiculeModele")
    @Mapping(target = "plaque", source = "request.plaque")
    @Mapping(target = "capaciteMaxKg", source = "request.capaciteMaxKg")
    Conducteur toConducteur(RegisterRequest request, String email, String keycloakId);
}