package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EquipementDto {

    private Long idEquipement;

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;
}