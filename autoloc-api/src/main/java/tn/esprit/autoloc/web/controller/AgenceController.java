package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceNbVehicules;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.ISimulationService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(
        name = "Gestion des agences",
        description = "API REST pour la gestion des agences de location de véhicules"
)
public class AgenceController {

    private final IAgenceService agenceService;
    private final ISimulationService iSimulationService;
    private final AgenceMapper mapper;

    @Operation(summary = "Lister toutes les agences",
            description = "Retourne la liste de toutes les agences enregistrées.")
    @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès")
    @GetMapping
    public List<AgenceDto> findAll() {
        return mapper.toDtoList(agenceService.findAll());
    }

    @Operation(summary = "Rechercher une agence par ID",
            description = "Retourne les informations d'une agence à partir de son identifiant.")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public AgenceDto findById(
            @Parameter(description = "Identifiant de l'agence", example = "1", required = true)
            @PathVariable Long id) {
        return mapper.toDto(agenceService.findById(id));
    }

    @Operation(summary = "Créer une agence",
            description = "Ajoute une nouvelle agence à la base de données.")
    @ApiResponse(responseCode = "200", description = "Agence créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données de l'agence invalides")
    @PostMapping
    public AgenceDto create(@Valid @RequestBody AgenceDto dto) {
        return mapper.toDto(agenceService.create(mapper.toEntity(dto)));
    }

    @Operation(summary = "Modifier une agence",
            description = "Met à jour les informations d'une agence existante.")
    @ApiResponse(responseCode = "200", description = "Agence modifiée avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("/{id}")
    public AgenceDto update(
            @Parameter(description = "Identifiant de l'agence à modifier", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AgenceDto dto) {
        return mapper.toDto(agenceService.update(id, mapper.toEntity(dto)));
    }

    @Operation(summary = "Supprimer une agence",
            description = "Supprime une agence existante après désaffectation de ses véhicules.")
    @ApiResponse(responseCode = "200", description = "Agence supprimée avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    public void delete(
            @Parameter(description = "Identifiant de l'agence à supprimer", example = "1", required = true)
            @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @GetMapping("/{id}/simuler")
    public ResponseEntity<String> simuler(
            @PathVariable Long id,
            @RequestParam int nbjours,
            @RequestParam VehiculeOffre offre) {

        Agence agence = agenceService.findById(id);
        return ResponseEntity.ok(iSimulationService.simuler(agence, nbjours, offre));
    }

    @PutMapping("/{id}/employes")
    public AgenceDto ajouterEmployes(@PathVariable Long id, @Valid @RequestBody AgenceDto dto) {
        return mapper.toDto(agenceService.ajouterEmployes(id, mapper.toEntity(dto)));
    }


    @PostMapping("/findByNom")
    public AgenceDto findByNom(@RequestParam String nom) {
        return mapper.toDto(agenceService.findByNom(nom));
    }

    @PostMapping("/findByAdresse")
    public List<AgenceDto>create(@RequestParam String adresse) {
        return mapper.toDtoList(agenceService.findByAdresse(adresse));
    }

    @GetMapping("/nb-vehicules")
    public List<AgenceNbVehicules> nbVehicules() {
        return agenceService.compterVehiculesParAgence();
    }
}