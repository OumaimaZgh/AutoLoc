package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;

@Component
public class RapportSimple implements RapportIO {
    @Override
    public void afficherEntete(Agence agence) {
        // Aucun affichage dans le comportement de base
    }

    @Override
    public String retournerTotal(double total) {
        return String.valueOf(total);
    }
}