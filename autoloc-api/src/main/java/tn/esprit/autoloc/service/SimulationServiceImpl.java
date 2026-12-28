
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;

@Service
@RequiredArgsConstructor
public class SimulationServiceImpl implements ISimulationService {

    private final IVehiculeService vehiculeService;

    @Override
    @ReportBehavior(type = ReportType.HYBRID)
    public String simuler(Agence agence, int nbjours, VehiculeOffre offre) {

        IAgenceReporter rapport = AgenceReporterFactory.createReport(this);

        rapport.putHeader(
                "===== SIMULATION DE L'AGENCE " + agence.getNom() + " =====\n"
        );

        rapport.putEffectif(
                "Nombre de véhicules : " + agence.getVehicules().size() + "\n"
        );

        rapport.putTarif(
                "Nombre de jours : " + nbjours + "\n"
        );

        double total = 0;

        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(
                    vehicule, nbjours, offre
            );
        }

        rapport.putTarif(
                "Offre appliquée : " + offre + "\n"
        );

        rapport.putTarif(
                "Montant total : " + total + " DT\n"
        );

        return rapport.getString();
    }
}
