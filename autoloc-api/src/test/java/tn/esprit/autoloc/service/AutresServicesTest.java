package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.enums.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutresServicesTest {

    private static final LocalDate JOUR =
            LocalDate.of(2026, 1, 1);

    // Methode commune pour tester les operations CRUD
    private <T> void verifierCrud(
            GenericServiceImpl<T, Long> service,
            JpaRepository<T, Long> repository,
            T source,
            T cible) {

        when(repository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assertTrue(service.check(source, true));
        assertSame(source, service.create(source));

        when(repository.findById(1L))
                .thenReturn(Optional.of(cible));

        assertSame(cible, service.findById(1L));
        assertSame(cible, service.update(1L, source));

        assertNotNull(service.getEntityName());
    }

    @Test
    void testClientService() {

        IClientRepository repo = mock(IClientRepository.class);
        ClientServiceImpl service = new ClientServiceImpl(repo);

        Client client = new Client();

        assertFalse(service.check(client, true));

        client.setNom("Ben Ali");
        client.setPrenom("Ahmed");
        client.setEmail("ahmed@example.com");

        Client cible = new Client();

        verifierCrud(service, repo, client, cible);

        assertEquals(client.getEmail(), cible.getEmail());
    }

    @Test
    void testEmployeService() {

        IEmployeRepository repo =
                mock(IEmployeRepository.class);

        EmployeServiceImpl service =
                new EmployeServiceImpl(repo);

        Employe employe = new Employe();

        assertFalse(service.check(employe, true));

        employe.setNom("Ahmed");
        employe.setPrenom("Ali");
        employe.setRole(RoleEmploye.AGENT);

        Employe cible = new Employe();

        verifierCrud(service, repo, employe, cible);

        assertEquals(RoleEmploye.AGENT, cible.getRole());
    }

    @Test
    void testEquipementService() {

        IEquipementRepository repo =
                mock(IEquipementRepository.class);

        EquipementServiceImpl service =
                new EquipementServiceImpl(repo);

        Equipement equipement = new Equipement();

        assertFalse(service.check(equipement, true));

        equipement.setLibelle("GPS");

        Equipement cible = new Equipement();

        verifierCrud(service, repo, equipement, cible);

        assertEquals("GPS", cible.getLibelle());
    }

    @Test
    void testContratService() {

        IContratRepository repo =
                mock(IContratRepository.class);

        ContratServiceImpl service =
                new ContratServiceImpl(repo);

        Contrat contrat = new Contrat();

        assertFalse(service.check(contrat, true));

        contrat.setDateSignature(JOUR);
        contrat.setMontantTotal(BigDecimal.valueOf(500));
        contrat.setValide(true);

        Contrat cible = new Contrat();

        verifierCrud(service, repo, contrat, cible);

        assertEquals(contrat.getMontantTotal(),
                cible.getMontantTotal());

        assertTrue(cible.isValide());

        int annee = LocalDate.now(
                ZoneId.of("Africa/Tunis")).getYear();

        when(repo.chercherSignesEntre(
                LocalDate.of(annee, 1, 1),
                LocalDate.of(annee, 12, 31)))
                .thenReturn(List.of(contrat));

        assertEquals(List.of(contrat),
                service.findSignesAnneeCourante());
    }

    @Test
    void testReservationService() {

        IReservationRepository repo =
                mock(IReservationRepository.class);

        ReservationServiceImpl service =
                new ReservationServiceImpl(repo);

        Reservation reservation = new Reservation();

        assertFalse(service.check(reservation, true));

        reservation.setDateDebut(JOUR);
        reservation.setDateFin(JOUR.plusDays(5));
        reservation.setStatut(StatutReservation.CONFIRMEE);

        Reservation cible = new Reservation();

        verifierCrud(service, repo, reservation, cible);

        assertEquals(StatutReservation.CONFIRMEE,
                cible.getStatut());

        reservation.setDateFin(JOUR.minusDays(1));

        assertFalse(service.check(reservation, true));
    }

    @Test
    void testPaiementService() {

        IPaiementRepository repo =
                mock(IPaiementRepository.class);

        PaiementServiceImpl service =
                new PaiementServiceImpl(repo);

        Paiement paiement = new Paiement();

        paiement.setMontant(BigDecimal.valueOf(100));
        paiement.setDatePaiement(JOUR);
        paiement.setModePaiement(ModePaiement.CARTE);

        Paiement cible = new Paiement();

        verifierCrud(service, repo, paiement, cible);

        assertEquals(paiement.getMontant(), cible.getMontant());
        assertEquals(ModePaiement.CARTE, cible.getModePaiement());
    }

    @Test
    void testMaintenanceService() {

        IMaintenanceRepository repo =
                mock(IMaintenanceRepository.class);

        IVehiculeRepository vehiculeRepo =
                mock(IVehiculeRepository.class);

        MaintenanceServiceImpl service =
                new MaintenanceServiceImpl(repo, vehiculeRepo);

        Maintenance maintenance = new Maintenance();

        assertFalse(service.check(maintenance, true));

        maintenance.setDateDebut(JOUR);
        maintenance.setDateFin(JOUR.plusDays(2));
        maintenance.setDescription("Vidange");

        Maintenance cible = new Maintenance();

        verifierCrud(service, repo, maintenance, cible);

        assertEquals("Vidange", cible.getDescription());

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);

        maintenance.setVehicule(vehicule);

        when(vehiculeRepo.findById(1L))
                .thenReturn(Optional.of(vehicule));

        assertSame(vehicule,
                service.create(maintenance).getVehicule());

        when(vehiculeRepo.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(maintenance));
    }
}