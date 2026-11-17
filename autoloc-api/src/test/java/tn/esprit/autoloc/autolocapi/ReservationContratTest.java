package tn.esprit.autoloc.autolocapi;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.repository.CrudRepository;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

interface ReservationRepositoryMock extends CrudRepository<Reservation, Long> {
}

interface ContratRepositoryMock2 extends CrudRepository<Contrat, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class ReservationContratTest {

    @Autowired
    private ReservationRepositoryMock reservationRepository;

    @Autowired
    private ContratRepositoryMock2 contratRepository;

    @Test
    void addReservationAvecContrat() {
        // 1. Le contrat doit exister en base avant la réservation (pas de cascade)
        Contrat c = new Contrat();
        c.setDateSignature(LocalDate.now());
        c.setMontantTotal(new BigDecimal("400.00"));
        c.setValide(true);
        c = contratRepository.save(c);

        // 2. La réservation porte la FK
        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(4));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setContrat(c);

        Reservation saved = reservationRepository.save(r);

        assertNotNull(saved.getIdReservation());
        assertNotNull(saved.getContrat().getIdContrat());
    }
}
