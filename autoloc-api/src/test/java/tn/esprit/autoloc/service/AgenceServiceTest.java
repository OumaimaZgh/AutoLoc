package tn.esprit.autoloc.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.AgenceNbVehicules;
import tn.esprit.autoloc.repository.AgenceNbEmployes;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AgenceServiceTest {

    private Agence agenceValide() {

        Agence agence = new Agence();

        agence.setNom("AutoLoc Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("Ariana");
        agence.setTelephone("22123456");

        return agence;
    }

    private record Contexte(
            IAgenceRepository repository,
            IEmployeService employeService,
            IAgenceService service,
            Agence agence
    ) {}

    private Contexte initialiser(boolean basic) {

        IAgenceRepository repository =
                mock(IAgenceRepository.class);

        IEmployeService employeService =
                mock(IEmployeService.class);

        IAgenceService service = basic
                ? new BasicAgenceServiceImpl(
                repository, employeService)
                : new AgenceServiceImpl(
                repository, employeService);

        Agence agence = agenceValide();

        when(repository.save(any(Agence.class)))
                .thenAnswer(i -> i.getArgument(0));

        return new Contexte(
                repository,
                employeService,
                service,
                agence
        );
    }

    // =================================
    // Test de validation
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testValidation(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();

        Agence agence = c.agence();
        Agence agenceInvalide = new Agence();

        assertTrue(service.check(agence, true));

        assertFalse(service.check(null, true));

        assertFalse(service.check(agenceInvalide, true));
    }

    // =================================
    // Test de creation
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testCreation(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();

        Agence agence = c.agence();

        assertSame(
                agence,
                service.create(agence)
        );

        agence.setIdAgence(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(agence)
        );

        Agence agenceInvalide = new Agence();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(agenceInvalide)
        );
    }

    // =================================
    // Test de recherche
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testRecherche(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        Agence agence = c.agence();

        // Liste des agences

        when(repository.findAll())
                .thenReturn(List.of(agence));

        assertEquals(
                1,
                service.findAll().size()
        );

        // Recherche par ID

        agence.setIdAgence(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(agence));

        assertSame(
                agence,
                service.findById(1L)
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        // Recherche par nom

        when(repository.findByNom("AutoLoc Tunis"))
                .thenReturn(List.of(agence));

        assertSame(
                agence,
                service.findByNom("AutoLoc Tunis")
        );

        // Recherche d'une agence inexistante

        when(repository.findByNom("Inconnue"))
                .thenReturn(List.of());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.findByNom("Inconnue")
        );

        // Recherche avec plusieurs resultats

        when(repository.findByNom("Double"))
                .thenReturn(
                        List.of(agence, agenceValide())
                );

        assertThrows(
                MultipleChoicesException.class,
                () -> service.findByNom("Double")
        );

        // Recherche par adresse

        when(repository.findByAdresseContainingIgnoreCase(
                "Ariana"))
                .thenReturn(List.of(agence));

        assertEquals(
                1,
                service.findByAdresse("Ariana").size()
        );
    }

    // =================================
    // Test de modification
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testModification(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        when(repository.findById(1L))
                .thenReturn(Optional.of(c.agence()));

        Agence modification = agenceValide();

        modification.setNom("AutoLoc Sousse");

        assertEquals(
                "AutoLoc Sousse",
                service.update(1L, modification).getNom()
        );

        Agence modificationInvalide = new Agence();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.update(
                        1L, modificationInvalide)
        );
    }

    // =================================
    // Test des vehicules
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testHasVehicules(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        Agence agence = c.agence();

        when(repository.findById(1L))
                .thenReturn(Optional.of(agence));

        assertFalse(service.hasVehicules(1L));

        Vehicule vehicule = new Vehicule();

        vehicule.setAgence(agence);

        agence.getVehicules().add(vehicule);

        assertTrue(service.hasVehicules(1L));
    }

    // =================================
    // Test d'ajout des employes
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testAjouterEmployes(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        Agence agence = c.agence();

        when(repository.findById(1L))
                .thenReturn(Optional.of(agence));

        Employe employe = new Employe();

        Agence ajout = agenceValide();

        ajout.getEmployees().add(employe);

        service.ajouterEmployes(1L, ajout);

        assertEquals(
                Integer.valueOf(1),
                agence.getEffectif()
        );

        assertSame(
                agence,
                employe.getAgence()
        );

        verify(c.employeService()).create(employe);
    }

    // =================================
    // Test des statistiques
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testStatistiques(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        // Nombre de vehicules par agence

        when(repository.compterVehiculesParAgence())
                .thenReturn(List.of(
                        new AgenceNbVehicules(
                                1L,
                                "AutoLoc",
                                1L
                        )
                ));

        assertEquals(
                1,
                service.compterVehiculesParAgence().size()
        );

        // Verification des effectifs

        when(repository.compterEmployesParAgence())
                .thenReturn(List.of(
                        new AgenceNbEmployes(
                                1L,
                                "AutoLoc",
                                2,
                                1L
                        ),
                        new AgenceNbEmployes(
                                2L,
                                "Agence 2",
                                null,
                                0L
                        )
                ));

        assertDoesNotThrow(service::checkEffectif);
    }

    // =================================
    // Test de suppression
    // =================================

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testSuppression(boolean basic) {

        Contexte c = initialiser(basic);

        IAgenceService service = c.service();
        IAgenceRepository repository = c.repository();

        Agence agence = c.agence();

        when(repository.findById(1L))
                .thenReturn(Optional.of(agence));

        Vehicule vehicule = new Vehicule();

        vehicule.setAgence(agence);

        agence.getVehicules().add(vehicule);

        if (basic) {

            when(repository.existsById(1L))
                    .thenReturn(true);

            service.deleteById(1L);

            verify(repository).deleteById(1L);

        } else {

            service.deleteById(1L);

            assertNull(vehicule.getAgence());

            assertTrue(
                    agence.getVehicules().isEmpty()
            );

            verify(repository).delete(agence);

            verify(repository).flush();
        }

        // Suppression d'une agence inexistante

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.deleteById(99L)
        );
    }
}