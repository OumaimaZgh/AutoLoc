package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.IClientRepository;
@Service
public class ClientServiceImpl extends GenericServiceImpl<Client, Long> implements IClientService {
    public ClientServiceImpl(IClientRepository repository) { super(repository); }

    @Override protected String getEntityName() { return "Client"; }
    @Override protected Long getId(Client e) { return e.getIdClient(); }

    @Override
    protected void setFields(Client s, Client t) {
        t.setNom(s.getNom());
        t.setPrenom(s.getPrenom());
        t.setEmail(s.getEmail());
        t.setTelephone(s.getTelephone());
        t.setNumPermis(s.getNumPermis());
        t.setDateInscription(s.getDateInscription());
    }

    @Override
    public boolean check(Client e, boolean isNew) {
        return e.getNom() != null && !e.getNom().isBlank()
                && e.getPrenom() != null && e.getEmail() != null && e.getEmail().contains("@");
    }
}
