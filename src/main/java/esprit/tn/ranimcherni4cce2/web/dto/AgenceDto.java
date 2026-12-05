package esprit.tn.ranimcherni4cce2.web.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class AgenceDto {

    private Long idAgence;
    private String nom;
    private String ville;
    private String adresse;
    private String telephone;
    private List<String> nomsEmployes;
    private List<String> immatriculationsVehicules;
}
