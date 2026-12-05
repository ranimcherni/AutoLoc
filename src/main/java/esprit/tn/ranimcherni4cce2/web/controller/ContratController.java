package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.Paiement;
import esprit.tn.ranimcherni4cce2.services.IContratServices;
import esprit.tn.ranimcherni4cce2.web.dto.ContratDto;
import esprit.tn.ranimcherni4cce2.web.mapper.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Contrat Controller - Ranim Cherni", description = "Gestion des contrats et paiements (cascade & composition) - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("contrats")
public class ContratController {

    private final IContratServices contratServices;
    private final DtoMapper mapper;

    @Operation(summary = "Obtenir un contrat par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
        @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @GetMapping("{id}")
    public ContratDto getContrat(@PathVariable Long id) {
        return mapper.toContratDto(contratServices.getContrat(id));
    }

    @Operation(summary = "Lister tous les contrats")
    @GetMapping({"", "all"})
    public List<ContratDto> getAllContrats() {
        return mapper.toContratDto(contratServices.getAll());
    }

    @Operation(summary = "Ajouter un paiement à un contrat")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paiement ajouté avec succès"),
        @ApiResponse(responseCode = "400", description = "Données du paiement invalides"),
        @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @PostMapping("{id}/paiements")
    public ContratDto ajouterPaiement(@PathVariable Long id, @RequestBody Paiement paiement) {
        return mapper.toContratDto(contratServices.ajouterPaiement(id, paiement));
    }

    @Operation(summary = "Retirer un paiement d'un contrat")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paiement retiré avec succès"),
        @ApiResponse(responseCode = "404", description = "Contrat ou paiement introuvable")
    })
    @DeleteMapping("{id}/paiements/{paiementId}")
    public ContratDto retirerPaiement(@PathVariable Long id, @PathVariable Long paiementId) {
        return mapper.toContratDto(contratServices.retirerPaiement(id, paiementId));
    }

    @Operation(summary = "Supprimer un contrat et ses paiements (cascade)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrat supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @DeleteMapping("{id}")
    public void supprimerContrat(@PathVariable Long id) {
        contratServices.supprimerContrat(id);
    }
}
