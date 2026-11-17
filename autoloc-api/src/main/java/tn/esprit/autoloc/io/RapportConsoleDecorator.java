package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
@Component
public class RapportConsoleDecorator implements RapportIO {
    private final RapportIO rapport;

    public RapportConsoleDecorator(RapportSimple rapport) {
        this.rapport = rapport;
    }

    @Override
    public void afficherEntete(Agence agence) {
        System.out.println("========== RAPPORT DE SIMULATION ==========");
        System.out.println("ID agence : " + agence.getIdAgence());
        System.out.println("Nom agence : " + agence.getNom());
        System.out.println("Téléphone : " + agence.getTelephone());
        System.out.println("===========================================");

        rapport.afficherEntete(agence);
    }

    @Override
    public String retournerTotal(double total) {
        return rapport.retournerTotal(total);
    }
}
