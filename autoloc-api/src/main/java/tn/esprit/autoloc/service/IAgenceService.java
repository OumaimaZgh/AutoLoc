package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceService
        extends IGenericService<Agence, Long>{
    boolean hasVehicules(Long id);

    Agence ajouterEmployes(Long idAgence, Agence agenceAvecEmployes);
    Agence findByNom(String nom);
    List<Agence> findByAdresse(String adresse);
}