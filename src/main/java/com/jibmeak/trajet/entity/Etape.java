package com.jibmeak.trajet.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name = "etape")
@Getter @Setter @NoArgsConstructor
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Trajet (composition) 1 --- 0..* Etape
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trajet_id", nullable = false)
    private Trajet trajet;

    private String ville;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point point;

    private int ordre;
    private LocalDateTime heureEstimee;
}