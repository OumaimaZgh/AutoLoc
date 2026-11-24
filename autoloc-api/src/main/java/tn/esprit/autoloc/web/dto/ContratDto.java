package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratDto(
        Long idContrat,
        @NotNull(message = "La date de signature est obligatoire") LocalDate dateSignature,
        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif") BigDecimal montantTotal,
        boolean valide) {
}