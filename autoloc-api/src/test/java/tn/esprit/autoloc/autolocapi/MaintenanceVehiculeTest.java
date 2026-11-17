package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.repository.CrudRepository;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.enums.StatutVehicule;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

interface MaintenanceRepositoryMock
        extends CrudRepository<Maintenance, Long> {
}

interface VehiculeRepositoryMock2
        extends CrudRepository<Vehicule, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class MaintenanceVehiculeTest {

    @Autowired
    private MaintenanceRepositoryMock maintenanceRepository;

    @Autowired
    private VehiculeRepositoryMock2 vehiculeRepository;

    @Test
    void addMaintenanceAvecVehicule() {

        Vehicule v = new Vehicule();

        v.setImmatriculation("MAINT-" + System.currentTimeMillis());
        v.setMarque("Peugeot");
        v.setModele("308");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("75.00"));
        v.setStatut(StatutVehicule.MAINTENANCE);

        v = vehiculeRepository.save(v);

        Maintenance m = new Maintenance();

        // Adapter aux attributs réels de Maintenance
        m.setVehicule(v);

        m = maintenanceRepository.save(m);

        assertNotNull(m.getIdMaintenance());
        assertNotNull(m.getVehicule());

        assertEquals(
                v.getIdVehicule(),
                m.getVehicule().getIdVehicule()
        );
    }
}