package com.jibmeak.positionGps.entity;

import com.jibmeak.reservation.entity.Reservation;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "position_gps")
@Getter @Setter @NoArgsConstructor
public class PositionGPS {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reservation (composition) 1 --- 0..* PositionGPS
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    private double latitude;
    private double longitude;

    @Column(name = "precision_m")
    private double precision;

    private LocalDateTime horodatage;
    private boolean consentementDonne;
    private boolean suiviActif;
}