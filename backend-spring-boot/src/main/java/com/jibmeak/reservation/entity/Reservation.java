package com.jibmeak.reservation.entity;

import com.jibmeak.achat.entity.Achat;
import com.jibmeak.colis.entity.Colis;
import com.jibmeak.message.entity.Message;
import com.jibmeak.positionGps.entity.PositionGPS;
import com.jibmeak.report.entity.Report;
import com.jibmeak.reservation.entity.enums.ReservationStatut;
import com.jibmeak.reservation.entity.enums.TypeReservation;
import com.jibmeak.payment.entity.Paiement;
import com.jibmeak.review.entity.Review;
import com.jibmeak.trajet.entity.Trajet;
import com.jibmeak.utilisateur.entity.Client;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "reservation")
@Getter @Setter @NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Client 1 --- 0..* Reservation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    // Trajet 1 --- 0..* Reservation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trajet_id", nullable = false)
    private Trajet trajet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeReservation type;                 // LIVRAISON ou ACHAT (RG04)

    private BigDecimal prixConvenu;
    private double scoreCompatibilite;

    @Enumerated(EnumType.STRING)
    private ReservationStatut statut = ReservationStatut.EN_ATTENTE;

    private LocalDateTime dateReservation;
    private LocalDateTime dateConfirmation;

    // Reservation (composition) 1 --- 0..1 Colis
    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Colis colis;

    // Reservation (composition) 1 --- 0..1 Achat
    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Achat achat;

    // Reservation (composition) 1 --- 0..* PositionGPS, Paiement, Message
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PositionGPS> positions = new ArrayList<>();

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Paiement> paiements = new ArrayList<>();

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Message> messages = new ArrayList<>();

    // Reservation 1 --- 0..* Review, Report
    @OneToMany(mappedBy = "reservation")
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "reservation")
    private List<Report> reports = new ArrayList<>();

    @PrePersist
    void onCreate() {
        dateReservation = LocalDateTime.now();
    }

    public void setColis(Colis colis) {
        this.colis = colis;
        if (colis != null) colis.setReservation(this);
    }

    public void setAchat(Achat achat) {
        this.achat = achat;
        if (achat != null) achat.setReservation(this);
    }

    public void confirmer() {
        this.statut = ReservationStatut.CONFIRMEE;
        this.dateConfirmation = LocalDateTime.now();
    }

    public void annuler() {
        this.statut = ReservationStatut.ANNULEE;
    }
}