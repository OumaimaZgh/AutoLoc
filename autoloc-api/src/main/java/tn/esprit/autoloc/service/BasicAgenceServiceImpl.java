package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;
import tn.esprit.autoloc.repository.AgenceNbVehicules;


@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService{

    private final IAgenceRepository agenceRepository;
    private final IEmployeService employeService;

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom()) && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public Agence create(Agence agence) {
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("identifiant non null!!!!");
        }
        if (!check(agence, true)) {
            throw new IllegalArgumentException("certains champs sont invalides !!!!");
        }
        return agenceRepository.save(agence);
    }

    @Override
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id.toString()));
    }

    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence agenceExistante = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        agenceExistante.setNom(agence.getNom());
        agenceExistante.setVille(agence.getVille());
        agenceExistante.setAdresse(agence.getAdresse());
        agenceExistante.setTelephone(agence.getTelephone());
        return agenceRepository.save(agenceExistante);
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id.toString());
        }
        agenceRepository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return false;
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Long idAgence, Agence agenceAvecEmployes) {
        Agence agence = update(idAgence, agenceAvecEmployes);

        List<Employe> nouveaux = new ArrayList<>(agenceAvecEmployes.getEmployees());
        for (Employe e : nouveaux) {
            agence.addEmploye(e);
            employeService.create(e);
        }

        agence.setEffectif(agence.getEmployees().size());
        return agenceRepository.save(agence);
    }

    @Override
    public Agence findByNom(String nom) {
        return null;
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return null;
    }
    @Override
    public List<AgenceNbVehicules> compterVehiculesParAgence() {
        return agenceRepository.compterVehiculesParAgence();
    }

}