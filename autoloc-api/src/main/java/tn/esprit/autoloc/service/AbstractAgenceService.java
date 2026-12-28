package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceNbVehicules;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

public abstract class AbstractAgenceService
        extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    protected static final String ENTITY_NAME = "Agence";

    protected AbstractAgenceService(
            IAgenceRepository agenceRepository) {

        super(agenceRepository);
    }

    protected IAgenceRepository getAgenceRepository() {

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
    public boolean hasVehicules(Long id) {

        Agence agence = findById(id);

        return agence.getVehicules() != null
                && !agence.getVehicules().isEmpty();
    }

    @Override
    public Agence findByNom(String nom) {

        List<Agence> agences =
                getAgenceRepository().findByNom(nom);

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

        return getAgenceRepository()
                .compterVehiculesParAgence();
    }
}