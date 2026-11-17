package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.CrudRepository;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.enums.StatutVehicule;
import tn.esprit.autoloc.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

interface VehiculeReservationRepositoryMock
        extends CrudRepository<Vehicule, Long> {
}

interface ReservationRepositoryMock2
        extends CrudRepository<Reservation, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class VehiculeReservationTest {

    @Autowired
    private VehiculeReservationRepositoryMock vehiculeRepository;

    @Autowired
    private ReservationRepositoryMock2 reservationRepository;

    @Test
    void addVehiculeAvecReservation() {

        Vehicule v = new Vehicule();
        v.setImmatriculation("RES-" + System.currentTimeMillis());
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("60.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);

        v = vehiculeRepository.save(v);

        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(3));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setVehicule(v);

        r = reservationRepository.save(r);

        assertNotNull(r.getIdReservation());
        assertNotNull(r.getVehicule());
        assertEquals(v.getIdVehicule(), r.getVehicule().getIdVehicule());
    }

    @Test
    @Transactional
    void deleteVehiculeSupprimeReservations() {

        Vehicule v = new Vehicule();
        v.setImmatriculation("DELRES-" + System.currentTimeMillis());
        v.setMarque("Dacia");
        v.setModele("Sandero");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("65.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);

        v = vehiculeRepository.save(v);

        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(2));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setVehicule(v);

        r = reservationRepository.save(r);

        Long reservationId = r.getIdReservation();

        vehiculeRepository.delete(v);

        assertFalse(reservationRepository.existsById(reservationId));
    }
}