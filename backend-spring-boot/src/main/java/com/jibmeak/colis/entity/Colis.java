package com.jibmeak.colis.entity;

import com.jibmeak.colis.entity.enums.RequestStatus;
import com.jibmeak.colis.entity.enums.TailleColis;
import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.utilisateur.entity.Client;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "colis")
@Getter @Setter @NoArgsConstructor
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reservation (composition) 1 --- 0..1 Colis
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    // Client 1 --- 0..* Colis (le destinataire est un Client)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_destinataire_id", nullable = false)
    private Client clientDestinataire;

    private String villeOrigine;
    private String adresseOrigine;
    private String villeDestination;
    private String adresseDestination;
    private String natureObjet;

    @Column(length = 1000)
    private String description;

    private String photo;
    private double poidsKg;
    private String dimensions;

    @Enumerated(EnumType.STRING)
    private TailleColis taille;

    private boolean fragile;
    private LocalDate dateSouhaitee;
    private BigDecimal fraisProposes;
    private String instructionsRemise;
    private String photoPriseEnCharge;
    private String codeRemise;
    private LocalDateTime dateRemise;
    private String confirmePar;

    @Enumerated(EnumType.STRING)
    private RequestStatus statut = RequestStatus.DRAFT;

    private LocalDateTime dateCreation;

    @PrePersist
    void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    public boolean validerCode(String code) {
        return codeRemise != null && codeRemise.equals(code);
    }
}