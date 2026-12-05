package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Equipement;

import java.util.List;

public interface IEquipementServices {
    Equipement addEquipement(Equipement equipement);
    Equipement getEquipement(Long id);
    List<Equipement> getAll();
    void deleteEquipement(Long id);
    Equipement affecterAgence(Long equipementId, Long agenceId);
    Equipement desaffecterAgence(Long equipementId, Long agenceId);
}

