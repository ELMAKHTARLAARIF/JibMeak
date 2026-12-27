
package com.jibmeak.utilisateur.repository;

import com.jibmeak.utilisateur.entity.Conducteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConducteurRepository
        extends JpaRepository<Conducteur, Long> {

    List<Conducteur> findByStatutVerification(String statutVerification);

}
