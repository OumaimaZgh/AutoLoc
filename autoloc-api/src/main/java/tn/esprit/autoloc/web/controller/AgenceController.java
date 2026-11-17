
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.ISimulationService;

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

    @Operation(
            summary = "Lister toutes les agences",
            description = "Retourne la liste de toutes les agences enregistrées."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès")
    })
    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    @Operation(
            summary = "Rechercher une agence par ID",
            description = "Retourne les informations d'une agence à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence trouvée"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @GetMapping("/{id}")
    public Agence findById(
            @Parameter(description = "Identifiant de l'agence", example = "1", required = true)
            @PathVariable Long id) {
        return agenceService.findById(id);
    }

    @Operation(
            summary = "Créer une agence",
            description = "Ajoute une nouvelle agence à la base de données."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données de l'agence invalides")
    })
    @PostMapping
    public Agence create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Informations de l'agence à créer",
                    required = true
            )
            @RequestBody Agence agence) {
        return agenceService.create(agence);
    }

    @Operation(
            summary = "Modifier une agence",
            description = "Met à jour les informations d'une agence existante."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence modifiée avec succès"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public Agence update(
            @Parameter(description = "Identifiant de l'agence à modifier", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations de l'agence",
                    required = true
            )
            @RequestBody Agence agence) {
        return agenceService.update(id, agence);
    }

    @Operation(
            summary = "Supprimer une agence",
            description = "Supprime une agence existante après désaffectation de ses véhicules."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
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

        return ResponseEntity.ok(
                iSimulationService.simuler(agence, nbjours, offre)
        );
    }
    @PutMapping("/{id}/employes")
    public Agence ajouterEmployes(@PathVariable Long id, @RequestBody Agence agence) {
        return agenceService.ajouterEmployes(id, agence);
    }
}
