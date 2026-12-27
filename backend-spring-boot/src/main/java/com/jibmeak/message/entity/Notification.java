package com.jibmeak.message.entity;

import com.jibmeak.utilisateur.entity.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "notification")
@Getter @Setter @NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Utilisateur 1 --- 0..* Notification
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    private String type;
    private String titre;

    @Column(length = 1000)
    private String contenu;

    private String canal;     // IN_APP, EMAIL, PUSH
    private boolean lue;

    @Column(name = "date_creation")
    private LocalDateTime date;

    @PrePersist
    void onCreate() {
        date = LocalDateTime.now();
    }
}