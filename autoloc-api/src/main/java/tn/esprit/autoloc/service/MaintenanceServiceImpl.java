package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
public class MaintenanceServiceImpl extends GenericServiceImpl<Maintenance, Long> implements IMaintenanceService {

    private final IVehiculeRepository vehiculeRepository;

    public MaintenanceServiceImpl(IMaintenanceRepository repository, IVehiculeRepository vehiculeRepository) {
        super(repository);
        this.vehiculeRepository = vehiculeRepository;
    }

    @Override protected String getEntityName() { return "Maintenance"; }
    @Override protected Long getId(Maintenance e) { return e.getIdMaintenance(); }

    @Override
    protected void setFields(Maintenance s, Maintenance t) {
        t.setDateDebut(s.getDateDebut());
        t.setDateFin(s.getDateFin());
        t.setDescription(s.getDescription());
        t.setVehicule(s.getVehicule());
    }

    @Override
    public boolean check(Maintenance e, boolean isNew) {
        return e.getDateDebut() != null && e.getDescription() != null
                && (e.getDateFin() == null || !e.getDateFin().isBefore(e.getDateDebut()));
    }

    @Override
    public Maintenance create(Maintenance m) {
        if (m.getVehicule() != null && m.getVehicule().getIdVehicule() != null) {
            Long idV = m.getVehicule().getIdVehicule();
            m.setVehicule(vehiculeRepository.findById(idV)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", String.valueOf(idV))));
        }
        return super.create(m);
    }
}

