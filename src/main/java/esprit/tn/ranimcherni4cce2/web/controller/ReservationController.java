package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.Contrat;
import esprit.tn.ranimcherni4cce2.domain.Paiement;
import esprit.tn.ranimcherni4cce2.domain.Reservation;
import esprit.tn.ranimcherni4cce2.services.IContratServices;
import esprit.tn.ranimcherni4cce2.services.IReservationServices;
import esprit.tn.ranimcherni4cce2.web.dto.ContratDto;
import esprit.tn.ranimcherni4cce2.web.dto.PaiementDto;
import esprit.tn.ranimcherni4cce2.web.dto.ReservationDto;
import esprit.tn.ranimcherni4cce2.web.dto.ReservationRequestDto;
import esprit.tn.ranimcherni4cce2.web.mapper.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Reservation Controller - Ranim Cherni", description = "Gestion des réservations et création de contrats - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("reservations")
public class ReservationController {

    private final IReservationServices reservationServices;
    private final IContratServices contratServices;
    private final DtoMapper mapper;

    @Operation(summary = "Créer une réservation")
    @PostMapping
    public ReservationDto addReservation(@RequestBody ReservationRequestDto dto) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(dto.getStatut());
        return mapper.toReservationDto(reservationServices.addReservation(reservation));
    }

    @Operation(summary = "Obtenir une réservation par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
        @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @GetMapping("{id}")
    public ReservationDto getReservation(@PathVariable Long id) {
        return mapper.toReservationDto(reservationServices.getReservation(id));
    }

    @Operation(summary = "Lister toutes les réservations")
    @GetMapping
    public List<ReservationDto> getAllReservations() {
        return mapper.toReservationDto(reservationServices.getAll());
    }

    @Operation(summary = "Supprimer une réservation")
    @DeleteMapping("{id}")
    public void deleteReservation(@PathVariable Long id) {
        reservationServices.deleteReservation(id);
    }

    @Operation(summary = "Créer le contrat d'une réservation (avec ses paiements en cascade)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrat créé et affecté avec succès"),
        @ApiResponse(responseCode = "400", description = "La réservation possède déjà un contrat"),
        @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @PostMapping("{id}/contrat")
    public ContratDto creerContratDeReservation(@PathVariable Long id, @RequestBody Contrat contrat) {
        return mapper.toContratDto(contratServices.creerContrat(id, contrat));
    }
}
