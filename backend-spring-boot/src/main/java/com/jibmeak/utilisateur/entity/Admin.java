package com.jibmeak.utilisateur.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter @Setter @NoArgsConstructor
public class Admin extends Utilisateur {

    private String poste;
}