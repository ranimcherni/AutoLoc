package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.Equipement;
import esprit.tn.ranimcherni4cce2.services.IEquipementServices;
import esprit.tn.ranimcherni4cce2.web.dto.EquipementDto;
import esprit.tn.ranimcherni4cce2.web.mapper.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipement Controller - Ranim Cherni", description = "Gestion des équipements - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("equipements")
public class EquipementController {

    private final IEquipementServices equipementServices;
    private final DtoMapper mapper;

    @Operation(summary = "Ajouter un équipement")
    @PostMapping
    public EquipementDto addEquipement(@RequestBody EquipementDto dto) {
        Equipement equipement = mapper.toEquipement(dto);
        return mapper.toEquipementDto(equipementServices.addEquipement(equipement));
    }

    @Operation(summary = "Obtenir un équipement par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Équipement trouvé"),
        @ApiResponse(responseCode = "404", description = "Équipement introuvable")
    })
    @GetMapping("{id}")
    public EquipementDto getEquipement(@PathVariable Long id) {
        return mapper.toEquipementDto(equipementServices.getEquipement(id));
    }

    @Operation(summary = "Lister tous les équipements")
    @GetMapping
    public List<EquipementDto> getAllEquipements() {
        return mapper.toEquipementDto(equipementServices.getAll());
    }

    @Operation(summary = "Supprimer un équipement")
    @DeleteMapping("{id}")
    public void deleteEquipement(@PathVariable Long id) {
        equipementServices.deleteEquipement(id);
    }

    @Operation(summary = "Affecter un équipement à une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté avec succès"),
            @ApiResponse(responseCode = "400", description = "Équipement déjà affecté"),
            @ApiResponse(responseCode = "404", description = "Équipement ou agence introuvable")
    })
    @PostMapping("{equipementId}/agence/{agenceId}")
    public EquipementDto affecterAgence(@PathVariable Long equipementId, @PathVariable Long agenceId) {
        return mapper.toEquipementDto(equipementServices.affecterAgence(equipementId, agenceId));
    }

    @Operation(summary = "Désaffecter un équipement d'une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement désaffecté avec succès"),
            @ApiResponse(responseCode = "400", description = "Équipement non affecté à cette agence"),
            @ApiResponse(responseCode = "404", description = "Équipement ou agence introuvable")
    })
    @DeleteMapping("{equipementId}/agence/{agenceId}")
    public EquipementDto desaffecterAgence(@PathVariable Long equipementId, @PathVariable Long agenceId) {
        return mapper.toEquipementDto(equipementServices.desaffecterAgence(equipementId, agenceId));
    }
}
