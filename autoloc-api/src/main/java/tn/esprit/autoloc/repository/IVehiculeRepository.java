package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule,Long> {
    java.util.Optional<Vehicule> findByImmatriculation(String immatriculation);
}

