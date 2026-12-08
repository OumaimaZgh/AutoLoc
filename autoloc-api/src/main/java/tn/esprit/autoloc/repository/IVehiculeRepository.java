package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarif);

    // Étape 10
    @Query("select v from Vehicule v where v.immatriculation = :immatriculation")
    Optional<Vehicule> chercherParImmatriculation(@Param("immatriculation") String immatriculation);

    // Étape 11
    @Query("select v from Vehicule v where v.agence.effectif >= :effectif")
    List<Vehicule> chercherParEffectifAgence(@Param("effectif") int effectif);

    // Étape 12
    @Query("select distinct v.marque from Vehicule v order by v.marque")
    List<String> listerMarques();

    // Étape 13
    @Query("select v from Vehicule v where v.tarifJournalier > "
            + "(select avg(w.tarifJournalier) from Vehicule w) order by v.tarifJournalier desc")
    List<Vehicule> chercherTarifSuperieurMoyenne();
}