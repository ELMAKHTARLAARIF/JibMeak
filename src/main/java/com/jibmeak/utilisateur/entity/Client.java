package com.jibmeak.utilisateur.entity;

import com.jibmeak.colis.entity.Colis;
import com.jibmeak.reservation.entity.Reservation;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "client")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter @Setter @NoArgsConstructor
public class Client extends Utilisateur {

    private int nombreReservations;

    // Client 1 --- 0..* Reservation (le client est l'expediteur)
    @OneToMany(mappedBy = "client")
    private List<Reservation> reservations = new ArrayList<>();

    // Client 1 --- 0..* Colis (le client est le destinataire)
    @OneToMany(mappedBy = "clientDestinataire")
    private List<Colis> colisRecus = new ArrayList<>();
}