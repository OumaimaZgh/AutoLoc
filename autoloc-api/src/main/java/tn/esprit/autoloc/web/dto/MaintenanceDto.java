package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MaintenanceDto(
        Long idMaintenance,
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        LocalDate dateFin,
        @NotBlank(message = "La description est obligatoire") String description,
        @NotNull(message = "Le véhicule est obligatoire") Long vehiculeId) {
}