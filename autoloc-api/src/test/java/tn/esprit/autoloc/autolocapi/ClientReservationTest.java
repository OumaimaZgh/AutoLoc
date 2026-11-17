package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.enums.StatutReservation;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

interface ClientRepositoryMock
        extends CrudRepository<Client, Long> {
}

interface ReservationRepositoryMock3
        extends CrudRepository<Reservation, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class ClientReservationTest {

    @Autowired
    private ClientRepositoryMock clientRepository;

    @Autowired
    private ReservationRepositoryMock3 reservationRepository;

    @Test
    void addClientAvecReservation() {

        Client client = new Client();

        // Adapter aux attributs réels de Client
        client.setNom("Dupont");
        client.setPrenom("Jean");

        client = clientRepository.save(client);

        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(5));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setClient(client);

        r = reservationRepository.save(r);

        assertNotNull(r.getIdReservation());
        assertNotNull(r.getClient());
        assertEquals(
                client.getIdClient(),
                r.getClient().getIdClient()
        );
    }

    @Test
    @Transactional
    void deleteClientSupprimeReservations() {

        Client client = new Client();

        // Adapter aux attributs réels de Client
        client.setNom("Client");
        client.setPrenom("Delete");

        client = clientRepository.save(client);

        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(3));
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setClient(client);

        r = reservationRepository.save(r);

        Long reservationId = r.getIdReservation();

        clientRepository.delete(client);

        assertFalse(
                reservationRepository.existsById(reservationId)
        );
    }
}