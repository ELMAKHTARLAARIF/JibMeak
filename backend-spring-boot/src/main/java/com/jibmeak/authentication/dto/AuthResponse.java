
package com.jibmeak.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private Long id;
    private String nomComplet;
    private String email;
    private String typeCompte;
    private String statut;
    private String statutVerification;

}
