package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long>{
    public VehiculeServiceImpl(IVehiculeRepository repository) { super(repository); }

    @Override protected String getEntityName() { return "Vehicule"; }
    @Override protected Long getId(Vehicule e) { return e.getIdVehicule(); }

    @Override
    protected void setFields(Vehicule s, Vehicule t) {
        t.setImmatriculation(s.getImmatriculation());
        t.setMarque(s.getMarque());
        t.setModele(s.getModele());
        t.setCategorie(s.getCategorie());
        t.setTarifJournalier(s.getTarifJournalier());
        t.setStatut(s.getStatut());
    }

    @Override
    public boolean check(Vehicule e, boolean isNew) {
        return e.getImmatriculation() != null && !e.getImmatriculation().isBlank()
                && e.getMarque() != null && e.getModele() != null
                && e.getCategorie() != null && e.getStatut() != null
                && e.getTarifJournalier() != null
                && e.getTarifJournalier().signum() > 0;
    }
}
