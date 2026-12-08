package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService service;
    private final VehiculeMapper mapper;
    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<VehiculeDto> findAll() {
        return mapper.toDtoList(service.findAll());
    }

    @GetMapping("/{id}")
    public VehiculeDto findById(@PathVariable Long id) {
        return mapper.toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto create(@Valid @RequestBody VehiculeDto dto) {
        return mapper.toDto(service.create(mapper.toEntity(dto)));
    }

    @PutMapping("/{id}")
    public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeDto dto) {
        return mapper.toDto(service.update(id, mapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteById(id);
    }

    @PutMapping("/{id}/desaffecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecter(@PathVariable Long id) {
        service.desaffecter(id);
    }

    @PutMapping("/{idVehicule}/agences/{idAgence}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        service.affecterAgence(idVehicule, idAgence);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        service.affecterEquipement(idVehicule, idEquipement);
    }

    @GetMapping("/tarif-min")
    public List<Vehicule> findByTarifMin(
            @RequestParam BigDecimal tarifMin) {

        return vehiculeService.findByTarifMin(tarifMin);
    }

    @GetMapping("/par-immatriculation")
    public VehiculeDto parImmatriculation(@RequestParam String immatriculation) {
        return mapper.toDto(service.findByImmatriculationJpql(immatriculation));
    }

    @GetMapping("/effectif-agence")
    public List<VehiculeDto> parEffectifAgence(@RequestParam int min) {
        return mapper.toDtoList(service.findByEffectifAgenceMin(min));
    }

    @GetMapping("/marques")
    public List<String> marques() {
        return service.findMarques();
    }

    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDto> tarifSuperieurMoyenne() {
        return mapper.toDtoList(service.findTarifSuperieurMoyenne());
    }

    @PostMapping("/defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto ajouterParDefaut() {
        return mapper.toDto(service.ajouterVehiculeParDefaut());
    }



}