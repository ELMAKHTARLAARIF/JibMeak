
package com.jibmeak.utilisateur.entity;

import com.jibmeak.trajet.entity.Trajet;
import com.jibmeak.utilisateur.entity.statut.StatutVerification;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "conducteur")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter
@Setter
@NoArgsConstructor
public class Conducteur extends Utilisateur {

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_verification", nullable = false)
    private StatutVerification statutVerification = StatutVerification.EN_ATTENTE;

    private String pieceIdentiteUrl;
    private String permisUrl;
    private String vehiculeMarque;
    private String vehiculeModele;
    private String plaque;

    private double capaciteMaxKg;
    private double noteMoyenne;

    private BigDecimal totalGains = BigDecimal.ZERO;

    // Conducteur 1 --- 0..* Trajet
    @OneToMany(mappedBy = "conducteur")
    private List<Trajet> trajets = new ArrayList<>();

    public boolean estVerifie() {
        return statutVerification == StatutVerification.VERIFIE;
    }
}
