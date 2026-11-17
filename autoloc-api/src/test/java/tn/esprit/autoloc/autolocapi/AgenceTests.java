package tn.esprit.autoloc.autolocapi;

import org.junit.jupiter.api.Disabled;
import org.springframework.data.domain.*;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.enums.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;
import java.util.HashSet;

import java.util.Set;

@Disabled("Ancien atelier")
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
public class AgenceTests {

    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;
    @Autowired
    private IAgenceRepository fullAgenceRepository;
    @Autowired
    private IAgenceService agenceService;

    private void addAgence(CrudRepository<Agence, Long> crudRepository) {

        int ms = (int) System.currentTimeMillis();
        Agence agence = new Agence();
        agence.setAdresse("1 Rue Hedi");
        agence.setNom("Agence ariana");
        agence.setTelephone("71585874-" + ms);
        agence.setVille("Tunis");


        Vehicule vehicle12 = new Vehicule();
        vehicle12.setCategorie(CategorieVehicule.SUV);
        vehicle12.setImmatriculation("785414TU96-"+ms);
        vehicle12.setMarque("Isuzu");
        vehicle12.setModele("DMax");
        vehicle12.setStatut(StatutVehicule.MAINTENANCE);
        vehicle12.setTarifJournalier(BigDecimal.valueOf(100));
        vehicle12.setAgence(agence);

        Vehicule vehicle13 = new Vehicule();
        vehicle13.setCategorie(CategorieVehicule.UTILITAIRE);
        vehicle13.setImmatriculation("785414TU95-"+ms);
        vehicle13.setMarque("Toyota");
        vehicle13.setModele("Yaris");
        vehicle13.setStatut(StatutVehicule.DISPONIBLE);
        vehicle13.setTarifJournalier(BigDecimal.valueOf(80));
        vehicle13.setAgence(agence);

        Set<Vehicule> vehicules = new HashSet<>();
        vehicules.add(vehicle12);
        vehicules.add(vehicle13);
        agence.setVehicules(vehicules);

        crudRepository.save(agence);
    }



    @Test
    public void createAgence() {
        Agence agence = new Agence();

        agence.setAdresse("1 Rue Hedi");
        agence.setNom("Agence Test");
        agence.setTelephone("71585874");
        agence.setVille("Tunis");

        Agence result = agenceService.create(agence);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getIdAgence());
        Assert.assertEquals("Agence Test", result.getNom());
    }

    @Test
    public void basicAddAgence() {
        addAgence(basicAgenceRepository);
    }

    @Test
    public void fullAddAgence() {
        addAgence(fullAgenceRepository);
    }
    private void loadAgence(CrudRepository<Agence, Long> crudRepository, String typeDepot) {
        Iterable<Agence> agences = crudRepository.findAll();

        StringBuilder sb = new StringBuilder();
        sb.append("Dépôt utilisé : ").append(typeDepot).append("\n\n");
        for (Agence a : agences) {
            sb.append("Agence ID : ").append(a.getIdAgence()).append("\n");
            sb.append("Nom : ").append(a.getNom()).append("\n");
            sb.append("Nombre de véhicules : ").append(a.getVehicules().size()).append("\n");
            for (Vehicule v : a.getVehicules()) {
                sb.append("   Véhicule ID : ").append(v.getIdVehicule())
                        .append(", Immatriculation : ").append(v.getImmatriculation())
                        .append("\n");
            }
            sb.append("\n");
        }
        Assert.fail(sb.toString());
    }

    @Test
    public void basicLoadAgence() {
        loadAgence(basicAgenceRepository, "basicAgenceRepository (CrudRepository)");
    }

    @Test
    public void fullLoadAgence() {
        loadAgence(fullAgenceRepository, "fullAgenceRepository (JpaRepository)");
    }

    //question 11

    @Test
    public void loadSortedAgences() {
        List<Agence> agences =
                fullAgenceRepository.findAll(Sort.by(Sort.Direction.DESC, "idAgence"));

        StringBuilder sb = new StringBuilder();
        sb.append("Agences triées par id décroissant\n");
        for (Agence a : agences) {
            sb.append("Agence ID : ").append(a.getIdAgence())
                    .append(" | Nom : ").append(a.getNom())
                    .append(" | Ville : ").append(a.getVille())
                    .append("\n");   // pas de détails sur les véhicules (Q13)
        }
        Assert.fail(sb.toString());
    }

    //Question 15
    @Test
    public void loadPagedAgences() {
        int taille = 2;
        Sort tri = Sort.by(Sort.Direction.DESC, "idAgence");

        Page<Agence> premiere = fullAgenceRepository.findAll(PageRequest.of(0, taille, tri));

        StringBuilder sb = new StringBuilder();
        sb.append("Agences triées par id décroissant, paginées par ").append(taille).append("\n");
        sb.append("Nombre total de pages : ").append(premiere.getTotalPages()).append("\n\n");

        for (int i = 0; i < premiere.getTotalPages(); i++) {
            Page<Agence> page = fullAgenceRepository.findAll(PageRequest.of(i, taille, tri));

            sb.append("--- Page en cours : ").append(page.getNumber()).append(" ---\n");
            for (Agence a : page.getContent()) {
                sb.append("Agence ID : ").append(a.getIdAgence())
                        .append(" | Nom : ").append(a.getNom())
                        .append(" | Ville : ").append(a.getVille())
                        .append("\n");
            }
            sb.append("\n");
        }
        Assert.fail(sb.toString());
    }
}

@Repository
interface AgenceRepositoryMock extends CrudRepository<Agence,Long> {}