package com.jibmeak.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Le nom complet est obligatoire")
    @Size(max = 150, message = "Le nom complet ne doit pas dépasser 150 caractères")
    private String nomComplet;

    @NotBlank(message = "L'adresse email est obligatoire")
    @Email(message = "L'adresse email est invalide")
    @Size(max = 254, message = "L'adresse email est trop longue")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 100,
            message = "Le mot de passe doit contenir entre 8 et 100 caractères")
    private String password;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    private String telephone;

    @NotBlank(message = "Le type de compte est obligatoire")
    private String typeCompte;

    // Informations spécifiques au conducteur
    private String pieceIdentiteUrl;

    private String permisUrl;

    private String vehiculeMarque;

    private String vehiculeModele;

    private String plaque;

    @Positive(message = "La capacité maximale doit être positive")
    private Double capaciteMaxKg;
}