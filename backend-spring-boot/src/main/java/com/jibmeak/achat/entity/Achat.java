package com.jibmeak.achat.entity;

import com.jibmeak.colis.entity.enums.RequestStatus;
import com.jibmeak.reservation.entity.Reservation;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "achat")
@Getter @Setter @NoArgsConstructor
public class Achat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reservation (composition) 1 --- 0..1 Achat
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    private String villeAchat;
    private String villeLivraison;
    private String adresseLivraison;
    private String nomProduit;
    private String categorie;

    @Column(length = 1000)
    private String description;

    private String photo;
    private String tailleCouleurModele;
    private String magasin;
    private String adresseMagasin;
    private String lienProduit;
    private BigDecimal budgetMax;
    private BigDecimal prixReel;
    private boolean achatAutorise;
    private String photoProduit;
    private String photoRecu;
    private LocalDateTime dateAchat;
    private BigDecimal fraisService;
    private LocalDate dateSouhaitee;
    private String codeRemise;
    private LocalDateTime dateRemise;

    @Enumerated(EnumType.STRING)
    private RequestStatus statut = RequestStatus.DRAFT;

    // RG08 : un depassement du budget exige un nouvel accord du client
    public boolean verifierBudget(BigDecimal prix) {
        return budgetMax != null && prix != null && prix.compareTo(budgetMax) <= 0;
    }
}