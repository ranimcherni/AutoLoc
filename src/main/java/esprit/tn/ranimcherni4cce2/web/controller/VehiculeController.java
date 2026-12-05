package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.CategorieVehicule;
import esprit.tn.ranimcherni4cce2.domain.StatutVehicule;
import esprit.tn.ranimcherni4cce2.services.IVehiculeServices;
import esprit.tn.ranimcherni4cce2.web.dto.NbVehiculesAgenceDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeRequestDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResponseDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResumeDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Vehicule Controller - Ranim Cherni", description = "Gestion des véhicules, équipements et agences - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("vehicules")
public class VehiculeController {

    private final IVehiculeServices vehiculeServices;

    // ==================== CRUD ====================

    @Operation(summary = "Ajouter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeServices.create(dto));
    }

    @Operation(summary = "Obtenir le détail d'un véhicule (agence + équipements)")
    @GetMapping("{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeServices.findById(id);
    }

    @Operation(summary = "Lister tous les véhicules (résumé)")
    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeServices.findAll();
    }

    @Operation(summary = "Mettre à jour un véhicule")
    @PutMapping("{id}")
    public VehiculeResponseDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeRequestDTO dto) {
        return vehiculeServices.update(id, dto);
    }

    @Operation(summary = "Supprimer un véhicule")
    @DeleteMapping("{id}")
    public void deleteVehicule(@PathVariable Long id) {
        vehiculeServices.deleteVehicule(id);
    }

    // ==================== Associations ====================

    @Operation(summary = "Affecter un équipement à un véhicule")
    @PutMapping("{id}/equipements/{equipementId}")
    public VehiculeResponseDTO affecterEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeServices.affecterEquipement(id, equipementId);
    }

    @Operation(summary = "Retirer un équipement d'un véhicule")
    @DeleteMapping("{id}/equipements/{equipementId}")
    public VehiculeResponseDTO desaffecterEquipement(@PathVariable Long id, @PathVariable Long equipementId) {
        return vehiculeServices.desaffecterEquipement(id, equipementId);
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @PutMapping("{id}/agence/{agenceId}")
    public VehiculeResponseDTO affecterAgence(@PathVariable Long id, @PathVariable Long agenceId) {
        return vehiculeServices.affecterAgence(id, agenceId);
    }

    @Operation(summary = "Transférer un véhicule vers une autre agence")
    @PutMapping("{id}/transferer/{agenceCibleId}")
    public VehiculeResponseDTO transfererVehicule(@PathVariable Long id, @PathVariable Long agenceCibleId) {
        return vehiculeServices.transfererVehicule(id, agenceCibleId);
    }

    @Operation(summary = "Désaffecter un véhicule de son agence")
    @DeleteMapping("{id}/agence/{agenceId}")
    public VehiculeResponseDTO desaffecterAgence(@PathVariable Long id, @PathVariable Long agenceId) {
        return vehiculeServices.desaffecterAgence(id, agenceId);
    }

    // ==================== Keywords ====================

    @Operation(summary = "K1 - Véhicules par marque")
    @GetMapping("marque/{marque}")
    public List<VehiculeResponseDTO> findByMarque(@PathVariable String marque) {
        return vehiculeServices.findByMarque(marque);
    }

    @Operation(summary = "K2 - Véhicules par catégorie et statut")
    @GetMapping("categorie/{categorie}/statut/{statut}")
    public List<VehiculeResponseDTO> findByCategorieAndStatut(@PathVariable CategorieVehicule categorie,
                                                              @PathVariable StatutVehicule statut) {
        return vehiculeServices.findByCategorieAndStatut(categorie, statut);
    }

    @Operation(summary = "K3 - Véhicules dont le tarif est entre min et max (tri croissant)")
    @GetMapping("tarif/{min}/{max}")
    public List<VehiculeResponseDTO> findByTarifEntre(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeServices.findByTarifEntre(min, max);
    }

    @Operation(summary = "K4 - Véhicules dont le modèle contient un mot-clé")
    @GetMapping("modele/{motCle}")
    public List<VehiculeResponseDTO> findByModeleContenant(@PathVariable String motCle) {
        return vehiculeServices.findByModeleContenant(motCle);
    }

    @Operation(summary = "K5 - Véhicules d'une liste de catégories (ex : SUV,BERLINE)")
    @GetMapping("categories/{categories}")
    public List<VehiculeResponseDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeServices.findByCategories(categories);
    }

    @Operation(summary = "K6 - Vérifier si une immatriculation existe")
    @GetMapping("existe/{immatriculation}")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeServices.existsByImmatriculation(immatriculation);
    }

    @Operation(summary = "K7 - Nombre de véhicules par statut")
    @GetMapping("count/{statut}")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return vehiculeServices.countByStatut(statut);
    }

    @Operation(summary = "K8 - Les 3 véhicules les moins chers")
    @GetMapping("top3-moins-chers")
    public List<VehiculeResponseDTO> findTop3MoinsChers() {
        return vehiculeServices.findTop3MoinsChers();
    }

    @Operation(summary = "K9 - Véhicules d'une agence")
    @GetMapping("agence/{agenceId}")
    public List<VehiculeResponseDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeServices.findByAgence(agenceId);
    }

    @Operation(summary = "K10 - Véhicules sans agence")
    @GetMapping("sans-agence")
    public List<VehiculeResponseDTO> findSansAgence() {
        return vehiculeServices.findSansAgence();
    }

    // ==================== Jointures ====================

    @Operation(summary = "J1 - Véhicules des agences d'une ville")
    @GetMapping("ville/{ville}")
    public List<VehiculeResponseDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeServices.findByVilleAgence(ville);
    }

    @Operation(summary = "J2 - Véhicules possédant un équipement")
    @GetMapping("equipement/{libelle}")
    public List<VehiculeResponseDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeServices.findByEquipement(libelle);
    }

    @Operation(summary = "J3 - Véhicules ayant au moins N équipements")
    @GetMapping("nb-equipements/{nb}")
    public List<VehiculeResponseDTO> findByNbEquipementsMin(@PathVariable long nb) {
        return vehiculeServices.findByNbEquipementsMin(nb);
    }

    @Operation(summary = "J4 - Véhicules réservés par un client")
    @GetMapping("client/{clientId}")
    public List<VehiculeResponseDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeServices.findReservesParClient(clientId);
    }

    @Operation(summary = "J5 - Véhicules jamais réservés")
    @GetMapping("jamais-reserves")
    public List<VehiculeResponseDTO> findJamaisReserves() {
        return vehiculeServices.findJamaisReserves();
    }

    @Operation(summary = "J6 - Véhicules en maintenance à une date (yyyy-MM-dd)")
    @GetMapping("maintenance/{date}")
    public List<VehiculeResponseDTO> findEnMaintenanceLe(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vehiculeServices.findEnMaintenanceLe(date);
    }

    @Operation(summary = "J8 - Nombre de véhicules par agence")
    @GetMapping("stats/agences")
    public List<NbVehiculesAgenceDTO> countVehiculesParAgence() {
        return vehiculeServices.countVehiculesParAgence();
    }
}
