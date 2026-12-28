package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.OffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.enums.StatutVehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private final Map<String, OffreStrategy> strategies;
    private final IAgenceRepository agenceRepository;
    private final IEquipementService equipementService;

    public VehiculeServiceImpl(IVehiculeRepository repository,
                               Map<String, OffreStrategy> strategies,
                               IAgenceRepository agenceRepository,
                               IEquipementService equipementService) {
        super(repository);
        this.strategies = strategies;
        this.agenceRepository = agenceRepository;
        this.equipementService = equipementService;
    }

    private IVehiculeRepository getVehiculeRepository() {
        return (IVehiculeRepository) repository;
    }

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

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        OffreStrategy strategy = strategies.get(offre.getBeanName());
        if (strategy == null) {
            throw new IllegalArgumentException("Offre non supportée : " + offre);
        }
        return strategy.calculer(vehicule.getTarifJournalier().doubleValue(), nbJours);
    }

    // ===== Chapitre 9 : affectation / désaffectation =====

    @Override
    @Transactional
    public void desaffecter(Long idVehicule) {
        findById(idVehicule).setAgence(null);   // dirty checking : pas de save()
    }

    @Override
    @Transactional
    public void affecterAgence(Long idVehicule, Long idAgence) {
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(idAgence)));
        findById(idVehicule).setAgence(agence);
    }

    @Override
    @Transactional
    public void affecterEquipement(Long idVehicule, Long idEquipement) {
        findById(idVehicule).getEquipements()
                .add(equipementService.findById(idEquipement));
    }

    // ===== Chapitre 11 : mots-clés JPA et JPQL =====

    @Override
    public List<Vehicule> findByTarifMin(BigDecimal tarifMin) {
        return getVehiculeRepository()
                .findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifMin);
    }

    @Override
    public Vehicule findByImmatriculationJpql(String immatriculation) {
        return getVehiculeRepository().chercherParImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        getEntityName(), "immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> findByEffectifAgenceMin(int effectif) {
        return getVehiculeRepository().chercherParEffectifAgence(effectif);
    }

    @Override
    public List<String> findMarques() {
        return getVehiculeRepository().listerMarques();
    }

    @Override
    public List<Vehicule> findTarifSuperieurMoyenne() {
        return getVehiculeRepository().chercherTarifSuperieurMoyenne();
    }

    // Étape 16 : véhicule par défaut, avec la date en cours dans l'immatriculation
    @Override
    public Vehicule ajouterVehiculeParDefaut() {
        String date = LocalDateTime.now(ZoneId.of("Africa/Tunis"))
                .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + date);
        vehicule.setMarque("Defaut");
        vehicule.setModele("Defaut");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(BigDecimal.valueOf(50));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return create(vehicule);
    }
}