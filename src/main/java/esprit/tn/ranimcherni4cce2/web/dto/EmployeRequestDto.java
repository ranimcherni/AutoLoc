package esprit.tn.ranimcherni4cce2.web.dto;

import esprit.tn.ranimcherni4cce2.domain.RoleEmploye;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmployeRequestDto {

    private String nom;
    private String prenom;
    private RoleEmploye role;
    private Long idAgence;
}
