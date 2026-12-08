package tn.esprit.autoloc.repository;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AgenceNbVehicules {
    private Long idAgence;
    private String nom;
    private Long nbVehicules;
}