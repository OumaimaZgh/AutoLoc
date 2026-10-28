package tn.esprit.autoloc.web.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "API REST de gestion des clients")
public class ClientController {
    private final IClientService service;

    @Operation(summary = "Lister les clients",
            description = "Retourne la liste de tous les clients.")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping
    public List<Client> findAll() {
        return service.findAll();
    }

    @Operation(summary = "Rechercher un client",
            description = "Récupère un client par son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client trouvé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    @GetMapping("/{id}")
    public Client findById(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Créer un client",
            description = "Ajoute un nouveau client.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(
            @RequestBody(description = "Informations du client", required = true)
            @org.springframework.web.bind.annotation.RequestBody Client client) {
        return service.create(client);
    }

    @Operation(summary = "Modifier un client",
            description = "Met à jour un client existant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client modifié"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    @PutMapping("/{id}")
    public Client update(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Nouvelles informations du client", required = true)
            @org.springframework.web.bind.annotation.RequestBody Client client) {
        return service.update(id, client);
    }

    @Operation(summary = "Supprimer un client",
            description = "Supprime un client par son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Client supprimé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long id) {
        service.deleteById(id);
    }
}

