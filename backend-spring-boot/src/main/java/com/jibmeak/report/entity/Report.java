package com.jibmeak.report.entity;

import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.utilisateur.entity.Admin;
import com.jibmeak.utilisateur.entity.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "report")
@Getter @Setter @NoArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Utilisateur 1 --- 0..* Report (celui qui ouvre le litige)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ouvert_par_id", nullable = false)
    private Utilisateur ouvertPar;

    // Admin 0..1 --- 0..* Report (celui qui le traite)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private Admin admin;

    // Reservation 1 --- 0..* Report
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    private String type;      // COLIS_NON_LIVRE, COLIS_ENDOMMAGE, ACHAT_INCORRECT, COMPORTEMENT

    @Column(length = 2000)
    private String description;

    private String preuves;
    private String statut = "OUVERT";

    @Column(length = 2000)
    private String decision;

    private LocalDateTime dateOuverture;
    private LocalDateTime dateResolution;

    @PrePersist
    void onCreate() {
        dateOuverture = LocalDateTime.now();
    }
}