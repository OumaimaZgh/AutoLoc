package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService service;

    @GetMapping
    public List<Vehicule> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule v) { return service.create(v); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.deleteById(id); }

    // Étapes 1-3
    @PutMapping("/{id}/desaffecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecter(@PathVariable Long id) { service.desaffecter(id); }

    // Étapes 4-5
    @PutMapping("/{idVehicule}/agences/{idAgence}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        service.affecterAgence(idVehicule, idAgence);
    }

    // Étapes 6-7
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        service.affecterEquipement(idVehicule, idEquipement);
    }
}