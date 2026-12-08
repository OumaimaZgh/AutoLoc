package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {
    public ContratServiceImpl(IContratRepository repository) { super(repository); }

    @Override protected String getEntityName() { return "Contrat"; }
    @Override protected Long getId(Contrat e) { return e.getIdContrat(); }

    @Override
    protected void setFields(Contrat s, Contrat t) {
        t.setDateSignature(s.getDateSignature());
        t.setMontantTotal(s.getMontantTotal());
        t.setValide(s.isValide());
    }

    @Override
    public boolean check(Contrat e, boolean isNew) {
        return e.getDateSignature() != null
                && e.getMontantTotal() != null && e.getMontantTotal().signum() >= 0;
    }
    private IContratRepository getContratRepository() {
        return (IContratRepository) repository;
    }

    @Override
    public List<Contrat> findSignesAnneeCourante() {
        int annee = LocalDate.now(ZoneId.of("Africa/Tunis")).getYear();
        return getContratRepository().chercherSignesEntre(
                LocalDate.of(annee, 1, 1), LocalDate.of(annee, 12, 31));
    }
}
