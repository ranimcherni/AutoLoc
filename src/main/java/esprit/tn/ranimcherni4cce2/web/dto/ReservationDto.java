package esprit.tn.ranimcherni4cce2.web.dto;

import esprit.tn.ranimcherni4cce2.domain.StatutReservation;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ReservationDto {

    private Long idReservation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private String immatriculationVehicule;
    private Long idVehicule;
    private String nomClient;
    private Long idClient;
}
