package com.jibmeak.review.entity;

import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.utilisateur.entity.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "review")
@Getter @Setter @NoArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Utilisateur 1 --- 0..* Review (auteur)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    // Reservation 1 --- 0..* Review
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    private int note;         // 1 a 5

    @Column(length = 1000)
    private String commentaire;

    private boolean modere;

    @Column(name = "date_creation")
    private LocalDateTime date;

    @PrePersist
    void onCreate() {
        date = LocalDateTime.now();
    }
}