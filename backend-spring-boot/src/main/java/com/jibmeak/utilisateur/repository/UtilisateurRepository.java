package com.jibmeak.utilisateur.repository;

import com.jibmeak.utilisateur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    Optional<Utilisateur> findByKeycloakId(String keycloakId);

    boolean existsByEmailIgnoreCase(String email);

}
