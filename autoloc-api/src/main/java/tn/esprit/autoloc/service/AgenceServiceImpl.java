package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;

import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;

import tn.esprit.autoloc.repository.AgenceNbEmployes;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@Primary
public class AgenceServiceImpl
        extends AbstractAgenceService {

    private final IEmployeService employeService;

    public AgenceServiceImpl(
            IAgenceRepository agenceRepository,
            IEmployeService employeService) {

        super(agenceRepository);

        this.employeService = employeService;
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

        Agence agence = findById(id);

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
    @Transactional
    public Agence ajouterEmployes(
            Long idAgence,
            Agence agenceAvecEmployes) {

        Agence agence = update(idAgence, agenceAvecEmployes);

        List<Employe> nouveaux =
                new ArrayList<>(agenceAvecEmployes.getEmployees());

        for (Employe employe : nouveaux) {

            agence.addEmploye(employe);

            employeService.create(employe);
        }

        agence.setEffectif(agence.getEmployees().size());

        return repository.save(agence);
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