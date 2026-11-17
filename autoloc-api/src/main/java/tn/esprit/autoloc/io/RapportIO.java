package tn.esprit.autoloc.io;

import tn.esprit.autoloc.domain.Agence;

public interface RapportIO {
    void afficherEntete(Agence agence);
    String retournerTotal(double total);
}
