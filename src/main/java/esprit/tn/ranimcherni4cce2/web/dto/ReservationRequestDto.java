package esprit.tn.ranimcherni4cce2.web.dto;

import esprit.tn.ranimcherni4cce2.domain.StatutReservation;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ReservationRequestDto {

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private Long idVehicule;
    private Long idClient;
}
