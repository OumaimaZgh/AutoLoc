package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record AgenceDto(
        Long idAgence,
        @NotBlank(message = "Le nom de l'agence est obligatoire") String nom,
        @NotBlank(message = "La ville est obligatoire") String ville,
        @NotBlank(message = "L'adresse est obligatoire") String adresse,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "^[0-9+ ()-]{8,20}$", message = "Le téléphone est invalide") String telephone,
        Integer effectif,
        @Valid List<EmployeDto> employees,
        List<VehiculeDto> vehicules) {
}