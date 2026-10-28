package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
@Service
public class PaiementServiceImpl extends GenericServiceImpl<Paiement, Long> implements IPaiementService {
    public PaiementServiceImpl(IPaiementRepository repository) { super(repository); }

    @Override protected String getEntityName() { return "Paiement"; }
    @Override protected Long getId(Paiement e) { return e.getIdPaiement(); }

    @Override
    protected void setFields(Paiement s, Paiement t) {
        t.setMontant(s.getMontant());
        t.setDatePaiement(s.getDatePaiement());
        t.setModePaiement(s.getModePaiement());
    }

    @Override
    public boolean check(Paiement e, boolean isNew) { return true; }   // API en lecture seule
}
