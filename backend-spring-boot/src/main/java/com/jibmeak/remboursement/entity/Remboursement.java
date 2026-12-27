package com.jibmeak.remboursement.entity;

import com.jibmeak.payment.entity.Paiement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "remboursement")
@Getter @Setter @NoArgsConstructor
public class Remboursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paiement_id", nullable = false)
    private Paiement paiement;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    private String motif;
    private String statut = "EN_ATTENTE";
    private String referenceExterne;
    private LocalDateTime dateDemande;
    private LocalDateTime dateTraitement;

    @PrePersist
    void onCreate() {
        dateDemande = LocalDateTime.now();
    }
}