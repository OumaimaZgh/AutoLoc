package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "API REST de gestion des contrats")
public class ContratController {

    private final IContratService service;
    private final ContratMapper mapper;

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping
    public List<ContratDto> findAll() {
        return mapper.toDtoList(service.findAll());
    }

    @Operation(summary = "Rechercher un contrat par ID")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public ContratDto findById(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id) {
        return mapper.toDto(service.findById(id));
    }

    @Operation(summary = "Créer un contrat")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDto create(@Valid @RequestBody ContratDto contrat) {
        return mapper.toDto(service.create(mapper.toEntity(contrat)));
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public ContratDto update(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ContratDto contrat) {
        return mapper.toDto(service.update(id, mapper.toEntity(contrat)));
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "Identifiant du contrat", example = "1")
            @PathVariable Long id) {
        service.deleteById(id);
    }

    @GetMapping("/annee-courante")
    public List<ContratDto> anneeCourante() {
        return mapper.toDtoList(service.findSignesAnneeCourante());
    }
}