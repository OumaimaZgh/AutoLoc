package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.enums.StatutVehicule;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

interface EquipementRepositoryMock extends CrudRepository<Equipement, Long> {
}

interface VehiculeRepositoryMock extends CrudRepository<Vehicule, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class VehiculeEquipementTest {

    @Autowired
    private EquipementRepositoryMock equipementRepository;

    @Autowired
    private VehiculeRepositoryMock vehiculeRepository;

    @Test
    void addVehiculeAvecEquipements() {
        // 1. Sans cascade : les équipements doivent exister avant
        Equipement gps = new Equipement();
        gps.setLibelle("GPS");
        gps = equipementRepository.save(gps);

        Equipement siegeBebe = new Equipement();
        siegeBebe.setLibelle("Siège bébé");
        siegeBebe = equipementRepository.save(siegeBebe);

        // 2. Le véhicule (côté propriétaire) porte la liaison
        Vehicule v = new Vehicule();
        v.setImmatriculation("EQ-" + System.currentTimeMillis());
        v.setMarque("Peugeot");
        v.setModele("208");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("70.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);

        v.getEquipements().add(gps);
        v.getEquipements().add(siegeBebe);

        Vehicule saved = vehiculeRepository.save(v);

        assertNotNull(saved.getIdVehicule());
        assertEquals(2, saved.getEquipements().size());
    }

    // Vérifie que la suppression n'est pas liée
    @Test
    @Transactional
    void deleteVehiculeNeSupprimePasEquipement() {
        Equipement e = new Equipement();
        e.setLibelle("Coffre de toit");
        e = equipementRepository.save(e);

        Vehicule v = new Vehicule();
        v.setImmatriculation("DEL-" + System.currentTimeMillis());
        v.setMarque("Dacia");
        v.setModele("Duster");
        v.setCategorie(CategorieVehicule.SUV);
        v.setTarifJournalier(new BigDecimal("90.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.getEquipements().add(e);
        v = vehiculeRepository.save(v);

        Long idEquipement = e.getIdEquipement();
        vehiculeRepository.delete(v);

        // l'équipement existe toujours
        assertTrue(equipementRepository.existsById(idEquipement));
    }
}
