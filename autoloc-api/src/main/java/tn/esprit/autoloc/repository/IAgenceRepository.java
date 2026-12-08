package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String adresse);

    // Étape 15 : agences avec leur nombre de véhicules (0 si aucun)
    @Query("select new tn.esprit.autoloc.repository.AgenceNbVehicules(a.idAgence, a.nom, count(v)) "
            + "from Agence a left join a.vehicules v group by a.idAgence, a.nom")
    List<AgenceNbVehicules> compterVehiculesParAgence();
}