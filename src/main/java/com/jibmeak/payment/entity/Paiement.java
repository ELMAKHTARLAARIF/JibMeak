package com.jibmeak.payment.entity;

import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.payment.entity.enums.MethodePaiement;
import com.jibmeak.payment.entity.enums.StatutPaiement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "paiement")
@Getter @Setter @NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reservation (composition) 1 --- 0..* Paiement
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    private BigDecimal prixProduit = BigDecimal.ZERO;
    private BigDecimal fraisService = BigDecimal.ZERO;
    private BigDecimal fraisPlateforme = BigDecimal.ZERO;
    private BigDecimal fraisSupplementaires = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private String devise = "MAD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MethodePaiement methode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    private String referenceExterne;   // id de la transaction / de la commande chez le prestataire
    private String referenceCapture;   // PayPal : id de la capture (necessaire pour rembourser)
    private String messageErreur;

    @Column(name = "date_creation")
    private LocalDateTime date;
    private LocalDateTime datePaiement;
    private LocalDateTime dateRemboursement;

    @PrePersist
    void onCreate() {
        date = LocalDateTime.now();
    }

    public BigDecimal calculerTotal() {
        total = prixProduit.add(fraisService).add(fraisPlateforme).add(fraisSupplementaires);
        return total;
    }
}