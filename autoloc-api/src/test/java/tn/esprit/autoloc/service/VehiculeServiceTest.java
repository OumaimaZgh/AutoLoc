package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.autoloc.calcul.StandardOffre;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.enums.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehiculeServiceTest {

    private IVehiculeRepository repository;
    private IAgenceRepository agenceRepository;
    private IEquipementService equipementService;
    private VehiculeServiceImpl service;
    private Vehicule vehicule;

    @BeforeEach
    void initialiser() {

        repository = mock(IVehiculeRepository.class);
        agenceRepository = mock(IAgenceRepository.class);
        equipementService = mock(IEquipementService.class);

        service = new VehiculeServiceImpl(
                repository,
                Map.of("standard", new StandardOffre()),
                agenceRepository,
                equipementService
        );

        vehicule = new Vehicule();
        vehicule.setImmatriculation("123-TUN-456");
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setTarifJournalier(BigDecimal.valueOf(100));
    }

    @Test
    void testValidationEtCreation() {

        assertTrue(service.check(vehicule, true));
        assertFalse(service.check(new Vehicule(), true));

        when(repository.save(any(Vehicule.class)))
                .thenAnswer(i -> i.getArgument(0));

        assertSame(vehicule, service.create(vehicule));

        vehicule.setTarifJournalier(BigDecimal.ZERO);

        assertFalse(service.check(vehicule, true));
    }

    @Test
    void testModification() {

        Vehicule ancien = new Vehicule();

        when(repository.findById(1L))
                .thenReturn(Optional.of(ancien));

        when(repository.save(ancien))
                .thenReturn(ancien);

        Vehicule resultat = service.update(1L, vehicule);

        assertEquals("Renault", resultat.getMarque());
        assertEquals("Clio", resultat.getModele());
    }

    @Test
    void testCalculTarif() {

        double total = service.calculTarif(
                vehicule, 3, VehiculeOffre.STANDARD
        );

        assertEquals(300.0, total, 0.001);

        assertThrows(IllegalArgumentException.class,
                () -> service.calculTarif(
                        vehicule, 3, VehiculeOffre.WEEKEND));
    }

    @Test
    void testAffectations() {

        Agence agence = new Agence();
        Equipement equipement = new Equipement();

        when(repository.findById(1L))
                .thenReturn(Optional.of(vehicule));

        when(agenceRepository.findById(2L))
                .thenReturn(Optional.of(agence));

        when(equipementService.findById(3L))
                .thenReturn(equipement);

        service.affecterAgence(1L, 2L);

        assertSame(agence, vehicule.getAgence());

        service.affecterEquipement(1L, 3L);

        assertTrue(vehicule.getEquipements()
                .contains(equipement));

        service.desaffecter(1L);

        assertNull(vehicule.getAgence());

        assertThrows(ResourceNotFoundException.class,
                () -> service.affecterAgence(1L, 99L));
    }

    @Test
    void testRecherches() {

        BigDecimal tarif = BigDecimal.valueOf(50);
        List<Vehicule> liste = List.of(vehicule);

        when(repository
                .findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif))
                .thenReturn(liste);

        assertEquals(liste, service.findByTarifMin(tarif));

        when(repository.chercherParImmatriculation("123-TUN-456"))
                .thenReturn(Optional.of(vehicule));

        assertSame(vehicule,
                service.findByImmatriculationJpql("123-TUN-456"));

        assertThrows(ResourceNotFoundException.class,
                () -> service.findByImmatriculationJpql("inconnue"));

        when(repository.chercherParEffectifAgence(5))
                .thenReturn(liste);

        assertEquals(liste, service.findByEffectifAgenceMin(5));

        when(repository.listerMarques())
                .thenReturn(List.of("Renault"));

        assertEquals(List.of("Renault"), service.findMarques());

        when(repository.chercherTarifSuperieurMoyenne())
                .thenReturn(liste);

        assertEquals(liste, service.findTarifSuperieurMoyenne());
    }

    @Test
    void testVehiculeParDefaut() {

        when(repository.save(any(Vehicule.class)))
                .thenAnswer(i -> i.getArgument(0));

        Vehicule resultat = service.ajouterVehiculeParDefaut();

        assertTrue(resultat.getImmatriculation().startsWith("DEF-"));
        assertEquals(BigDecimal.valueOf(50),
                resultat.getTarifJournalier());

        assertEquals(StatutVehicule.DISPONIBLE,
                resultat.getStatut());
    }

    @Test
    void testSimulation() {

        Agence agence = new Agence();
        agence.setNom("AutoLoc");
        agence.getVehicules().add(vehicule);

        SimulationServiceImpl simulationService =
                new SimulationServiceImpl(service);

        String rapport = simulationService.simuler(
                agence, 3, VehiculeOffre.STANDARD
        );

        assertTrue(rapport.contains("300.0 DT"));
    }
}