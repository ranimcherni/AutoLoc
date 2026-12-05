package esprit.tn.ranimcherni4cce2.web.dto;

import esprit.tn.ranimcherni4cce2.domain.CategorieVehicule;
import esprit.tn.ranimcherni4cce2.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

public record VehiculeResponseDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String nomAgence,
        List<String> equipements
) {
}
