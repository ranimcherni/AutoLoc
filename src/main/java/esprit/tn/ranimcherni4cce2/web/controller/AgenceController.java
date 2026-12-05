package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.Agence;
import esprit.tn.ranimcherni4cce2.services.IAgenceServices;
import esprit.tn.ranimcherni4cce2.web.dto.AgenceDto;
import esprit.tn.ranimcherni4cce2.web.dto.AgenceRequestDto;
import esprit.tn.ranimcherni4cce2.web.mapper.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Agence Controller - Ranim Cherni", description = "Gestion des agences, affectations employés et véhicules - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("agences")
public class AgenceController {

    private final IAgenceServices agenceServices;
    private final DtoMapper mapper;

    @Operation(summary = "Ajouter une agence")
    @PostMapping({"", "add"})
    public AgenceDto addAgence(@RequestBody AgenceRequestDto dto) {
        Agence agence = mapper.toAgence(dto);
        return mapper.toAgenceDto(agenceServices.addAgence(agence));
    }

    @Operation(summary = "Obtenir une agence par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Agence trouvée"),
        @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @GetMapping("{id}")
    public AgenceDto getAgence(@PathVariable Long id) {
        return mapper.toAgenceDto(agenceServices.getAgence(id));
    }

    @Operation(summary = "Lister toutes les agences")
    @GetMapping({"", "all"})
    public List<AgenceDto> getAllAgences() {
        return mapper.toAgenceDto(agenceServices.getAll());
    }

    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employé affecté avec succès"),
        @ApiResponse(responseCode = "400", description = "Employé déjà affecté"),
        @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")
    })
    @PostMapping("{agenceId}/employes/{employeId}")
    public AgenceDto affecterEmploye(@PathVariable Long agenceId, @PathVariable Long employeId) {
        return mapper.toAgenceDto(agenceServices.affecterEmploye(agenceId, employeId));
    }

    @Operation(summary = "Désaffecter un employé d'une agence")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employé désaffecté avec succès"),
        @ApiResponse(responseCode = "400", description = "Employé non affecté à cette agence"),
        @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")
    })
    @DeleteMapping("{agenceId}/employes/{employeId}")
    public AgenceDto desaffecterEmploye(@PathVariable Long agenceId, @PathVariable Long employeId) {
        return mapper.toAgenceDto(agenceServices.desaffecterEmploye(agenceId, employeId));
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Véhicule affecté avec succès"),
        @ApiResponse(responseCode = "400", description = "Véhicule déjà affecté"),
        @ApiResponse(responseCode = "404", description = "Agence ou véhicule introuvable")
    })
    @PostMapping("{agenceId}/vehicules/{vehiculeId}")
    public AgenceDto affecterVehicule(@PathVariable Long agenceId, @PathVariable Long vehiculeId) {
        return mapper.toAgenceDto(agenceServices.affecterVehicule(agenceId, vehiculeId));
    }

    @Operation(summary = "Désaffecter un véhicule d'une agence")
    @DeleteMapping("{agenceId}/vehicules/{vehiculeId}")
    public AgenceDto desaffecterVehicule(@PathVariable Long agenceId, @PathVariable Long vehiculeId) {
        return mapper.toAgenceDto(agenceServices.desaffecterVehicule(agenceId, vehiculeId));
    }

    @Operation(summary = "Transférer un véhicule vers une autre agence")
    @PutMapping("vehicules/{vehiculeId}/transferer/{agenceCibleId}")
    public AgenceDto transfererVehicule(@PathVariable Long vehiculeId, @PathVariable Long agenceCibleId) {
        agenceServices.transfererVehicule(vehiculeId, agenceCibleId);
        return mapper.toAgenceDto(agenceServices.getAgence(agenceCibleId));
    }
}
