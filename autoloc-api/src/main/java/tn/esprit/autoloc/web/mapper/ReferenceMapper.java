package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Vehicule;

@Component
public class ReferenceMapper {

    public Agence toAgence(Long id) {
        if (id == null) {
            return null;
        }
        Agence a = new Agence();
        a.setIdAgence(id);
        return a;
    }

    public Vehicule toVehicule(Long id) {
        if (id == null) {
            return null;
        }
        Vehicule v = new Vehicule();
        v.setIdVehicule(id);
        return v;
    }

    public Client toClient(Long id) {
        if (id == null) {
            return null;
        }
        Client c = new Client();
        c.setIdClient(id);
        return c;
    }

    public Contrat toContrat(Long id) {
        if (id == null) {
            return null;
        }
        Contrat c = new Contrat();
        c.setIdContrat(id);
        return c;
    }
}