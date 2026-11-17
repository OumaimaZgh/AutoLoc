package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.repository.CrudRepository;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

interface ContratRepositoryMock3
        extends CrudRepository<Contrat, Long> {
}

interface PaiementRepositoryMock
        extends CrudRepository<Paiement, Long> {
}
@Disabled("Ancien atelier")
@SpringBootTest
class ContratPaiementTest {

    @Autowired
    private ContratRepositoryMock3 contratRepository;

    @Autowired
    private PaiementRepositoryMock paiementRepository;

    @Test
    void addContratAvecPaiement() {

        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now());
        contrat.setMontantTotal(new BigDecimal("500.00"));
        contrat.setValide(true);

        contrat = contratRepository.save(contrat);

        Paiement paiement = new Paiement();

        // Adapter aux attributs réels de Paiement
        paiement.setMontant(new BigDecimal("500.00"));
        paiement.setContrat(contrat);

        paiement = paiementRepository.save(paiement);

        assertNotNull(paiement.getIdPaiement());
        assertNotNull(paiement.getContrat());

        assertEquals(
                contrat.getIdContrat(),
                paiement.getContrat().getIdContrat()
        );
    }
}