package com.jibmeak.trajet.entity;

import com.jibmeak.trajet.entity.enums.TrajetStatut;
import com.jibmeak.reservation.entity.Reservation;
import com.jibmeak.utilisateur.entity.Conducteur;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name = "trajet")
@Getter @Setter @NoArgsConstructor
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Conducteur 1 --- 0..* Trajet
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private Conducteur conducteur;

    private String villeDepart;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point pointDepart;

    private String villeArrivee;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point pointArrivee;

    private LocalDateTime dateDepart;
    private LocalDateTime dateArrivee;
    private double capaciteDisponible;
    private double poidsMax;
    private String dimensionsMax;
    private String servicesAcceptes;      // LIVRAISON, ACHAT ou les deux
    private BigDecimal fraisSouhaites;

    @Enumerated(EnumType.STRING)
    private TrajetStatut statut = TrajetStatut.PLANIFIE;

    // Trajet (composition) 1 --- 0..* Etape
    @OneToMany(mappedBy = "trajet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<Etape> etapes = new ArrayList<>();

    // Trajet 1 --- 0..* Reservation
    @OneToMany(mappedBy = "trajet")
    private List<Reservation> reservations = new ArrayList<>();

    public void ajouterEtape(Etape etape) {
        etape.setTrajet(this);
        etapes.add(etape);
    }

    public boolean verifierCapacite(double poidsKg) {
        return poidsKg <= capaciteDisponible;
    }
}