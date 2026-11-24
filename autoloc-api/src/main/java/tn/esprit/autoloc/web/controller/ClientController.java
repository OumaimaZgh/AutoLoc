package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDto;
import tn.esprit.autoloc.web.mapper.ClientMapper;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "API REST de gestion des clients")
public class ClientController {
    private final IClientService service;
    private final ClientMapper mapper;

    @Operation(summary = "Lister les clients",
            description = "Retourne la liste de tous les clients.")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping
    public List<ClientDto> findAll() {
        return mapper.toDtoList(service.findAll());
    }

    @Operation(summary = "Rechercher un client",
            description = "Récupère un client par son identifiant.")
    @ApiResponse(responseCode = "200", description = "Client trouvé")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @GetMapping("/{id}")
    public ClientDto findById(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id) {
        return mapper.toDto(service.findById(id));
    }

    @Operation(summary = "Créer un client",
            description = "Ajoute un nouveau client.")
    @ApiResponse(responseCode = "201", description = "Client créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto create(@Valid @RequestBody ClientDto client) {
        return mapper.toDto(service.create(mapper.toEntity(client)));
    }

    @Operation(summary = "Modifier un client",
            description = "Met à jour un client existant.")
    @ApiResponse(responseCode = "200", description = "Client modifié")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @PutMapping("/{id}")
    public ClientDto update(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ClientDto client) {
        return mapper.toDto(service.update(id, mapper.toEntity(client)));
    }

    @Operation(summary = "Supprimer un client",
            description = "Supprime un client par son identifiant.")
    @ApiResponse(responseCode = "204", description = "Client supprimé")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id) {
        service.deleteById(id);
    }
}