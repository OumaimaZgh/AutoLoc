
package tn.esprit.autoloc.service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceNbEmployes;
import tn.esprit.autoloc.repository.AgenceNbVehicules;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class BasicAgenceServiceImpl
        extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private static final String ENTITY_NAME = "Agence";

    private final IEmployeService employeService;

    public BasicAgenceServiceImpl(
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
                && !agence.getNom().isBlank()
                && agence.getVille() != null
                && !agence.getVille().isBlank()
                && agence.getAdresse() != null
                && !agence.getAdresse().isBlank()
                && agence.getTelephone() != null
                && !agence.getTelephone().isBlank();
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);

        return agence.getVehicules() != null
                && !agence.getVehicules().isEmpty();
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(
            Long idAgence,
            Agence agenceAvecEmployes) {

        Agence agence = update(idAgence, agenceAvecEmployes);

        List<Employe> nouveaux =
                agenceAvecEmployes.getEmployees() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(agenceAvecEmployes.getEmployees());

        for (Employe employe : nouveaux) {
            agence.addEmploye(employe);
            employeService.create(employe);
        }

        agence.setEffectif(agence.getEmployees().size());

        return repository.save(agence);
    }

    @Override
    public Agence findByNom(String nom) {

        List<Agence> agences = getAgenceRepository().findByNom(nom);

        if (agences.isEmpty()) {
            throw new ResourceNotFoundException(
                    ENTITY_NAME, "nom", nom
            );
        }

        if (agences.size() > 1) {
            throw new MultipleChoicesException(
                    ENTITY_NAME, "nom", nom
            );
        }

        return agences.get(0);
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
    public void checkEffectif() {

        List<AgenceNbEmployes> agences =
                getAgenceRepository().compterEmployesParAgence();

        for (AgenceNbEmployes agence : agences) {

            int effectif = agence.effectif() == null
                    ? 0
                    : agence.effectif();

            long nbEmployes = agence.nbEmployes();

            if (effectif != nbEmployes) {
                log.warn(
                        "Incohérence agence {} ({}) : effectif = {}, employés réels = {}",
                        agence.idAgence(),
                        agence.nom(),
                        effectif,
                        nbEmployes
                );
            }
        }
    }
}
