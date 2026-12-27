package com.jibmeak.message.entity;

import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.utilisateur.entity.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "message")
@Getter @Setter @NoArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Utilisateur 1 --- 0..* Message (auteur)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    // Reservation (composition) 1 --- 0..* Message
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Column(length = 2000)
    private String contenu;

    private String pieceJointe;
    private LocalDateTime dateEnvoi;
    private boolean lu;

    @PrePersist
    void onCreate() {
        dateEnvoi = LocalDateTime.now();
    }
}