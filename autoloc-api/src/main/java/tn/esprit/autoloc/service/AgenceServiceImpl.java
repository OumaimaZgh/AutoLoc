
package tn.esprit.autoloc.service;

import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Primary;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
@Primary
public class AgenceServiceImpl
        extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private final IVehiculeRepository vehiculeRepository;

    public AgenceServiceImpl(
            IAgenceRepository agenceRepository,
            IVehiculeRepository vehiculeRepository) {
        super(agenceRepository);
        this.vehiculeRepository = vehiculeRepository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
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
                        new ResourceNotFoundException("Agence", String.valueOf(id))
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
                        new ResourceNotFoundException("Agence", String.valueOf(id))
                );

        return agence.getVehicules() != null
                && !agence.getVehicules().isEmpty();
    }
}
