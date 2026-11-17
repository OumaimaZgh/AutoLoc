package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.io.RapportIO;

@Service
@RequiredArgsConstructor
public class SimulationServiceImpl implements ISimulationService {

    private final IVehiculeService vehiculeService;
    private final RapportFactory rapportFactory;

    @Override
    public String simuler(Agence agence, int nbjours, VehiculeOffre offre) {
        RapportIO rapport = rapportFactory.creerRapport();
        rapport.afficherEntete(agence);

        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbjours, offre);
        }
        return rapport.retournerTotal(total);
    }
}