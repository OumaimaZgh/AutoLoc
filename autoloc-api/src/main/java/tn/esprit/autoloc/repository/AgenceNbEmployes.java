package tn.esprit.autoloc.repository;

public record AgenceNbEmployes(
        Long idAgence,
        String nom,
        Integer effectif,
        Long nbEmployes
) {
}