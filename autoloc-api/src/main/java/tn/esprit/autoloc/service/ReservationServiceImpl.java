package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IReservationRepository;
@Service
public class ReservationServiceImpl extends GenericServiceImpl<Reservation, Long> implements IReservationService {
    public ReservationServiceImpl(IReservationRepository repository) { super(repository); }

    @Override protected String getEntityName() { return "Reservation"; }
    @Override protected Long getId(Reservation e) { return e.getIdReservation(); }

    @Override
    protected void setFields(Reservation s, Reservation t) {
        t.setDateDebut(s.getDateDebut());
        t.setDateFin(s.getDateFin());
        t.setStatut(s.getStatut());
        t.setVehicule(s.getVehicule());
        t.setClient(s.getClient());
        t.setContrat(s.getContrat());
    }

    @Override
    public boolean check(Reservation e, boolean isNew) {
        return e.getDateDebut() != null && e.getDateFin() != null
                && !e.getDateFin().isBefore(e.getDateDebut())
                && e.getStatut() != null;
    }
}
