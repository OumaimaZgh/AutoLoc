
package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.AgenceNbEmployes;
import tn.esprit.autoloc.repository.AgenceNbVehicules;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@Primary
public class AgenceServiceImpl
        extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private static final String ENTITY_NAME = "Agence";

    private final IEmployeService employeService;

    public AgenceServiceImpl(
            IAgenceRepository agenceRepository,
            IEmployeService employeService) {

        super(agenceRepository);
        this.employeService = employeService;
    }

    private IAgenceRepository getAgenceRepository() {
        return (IAgenceRepository) repository;
    }

    @Override
    protected String getEntityName() {
        return ENTITY_NAME;
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && agence.getNom() != null
                && !agence.getNom().trim().isEmpty()
                && agence.getVille() != null
                && !agence.getVille().trim().isEmpty()
                && agence.getAdresse() != null
                && !agence.getAdresse().trim().isEmpty()
                && agence.getTelephone() != null
                && !agence.getTelephone().trim().isEmpty();
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Agence agence = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ENTITY_NAME,
                                String.valueOf(id)
                        )
                );

        if (agence.getVehicules() != null) {
            for (Vehicule vehicule : agence.getVehicules()) {
                vehicule.setAgence(null);
            }
            agence.getVehicules().clear();
        }

        repository.delete(agence);
        repository.flush();
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ENTITY_NAME,
                                String.valueOf(id)
                        )
                );

        return agence.getVehicules() != null
                && !agence.getVehicules().isEmpty();
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(
            Long idAgence,
            Agence agenceAvecEmployes) {

        // 1. Mettre à jour l'agence
        Agence agence = update(idAgence, agenceAvecEmployes);

        // 2. Ajouter les employés
        List<Employe> nouveaux =
                new ArrayList<>(agenceAvecEmployes.getEmployees());

        for (Employe e : nouveaux) {
            agence.addEmploye(e);
            employeService.create(e);
        }

        // 3. Mettre à jour l'effectif
        agence.setEffectif(agence.getEmployees().size());

        return repository.save(agence);
    }

    @Override
    public Agence findByNom(String nom) {
        var list = getAgenceRepository().findByNom(nom);

        if (list.isEmpty()) {
            throw new ResourceNotFoundException(
                    getEntityName(), "nom", nom
            );
        }

        if (list.size() > 1) {
            throw new MultipleChoicesException(
                    getEntityName(), "nom", nom
            );
        }

        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return getAgenceRepository()
                .findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceNbVehicules> compterVehiculesParAgence() {
        return getAgenceRepository().compterVehiculesParAgence();
    }

    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {

        IAgenceReporter reporter =
                AgenceReporterFactory.createReport(this);

        reporter.putHeader(
                "La vérification de l'effectif est en cours..."
        );

        for (AgenceNbEmployes agence :
                getAgenceRepository().compterEmployesParAgence()) {

            int effectif = agence.effectif() == null
                    ? 0
                    : agence.effectif();

            long nbEmployes = agence.nbEmployes();

            if (effectif != nbEmployes) {
                reporter.putEffectif(
                        "Incohérence agence " + agence.idAgence()
                                + " (" + agence.nom() + ") : effectif = "
                                + effectif
                                + ", employés réels = " + nbEmployes
                );
            }
        }
    }
}
