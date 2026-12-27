
package com.jibmeak.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    // Common information

    @NotBlank(message = "Le nom complet est obligatoire.")
    @Size(max = 150)
    private String nomComplet;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Adresse e-mail invalide.")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, max = 100)
    private String password;

    @Size(max = 30)
    private String telephone;

    // CLIENT or CONDUCTEUR

    @NotBlank(message = "Veuillez choisir un type de compte.")
    private String typeCompte;

    // Conducteur information

    private String pieceIdentiteUrl;

    private String permisUrl;

    private String vehiculeMarque;

    private String vehiculeModele;

    private String plaque;

    private Double capaciteMaxKg;
}
