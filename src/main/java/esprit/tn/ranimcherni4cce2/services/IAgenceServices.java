package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Agence;
import esprit.tn.ranimcherni4cce2.domain.Vehicule;

import java.util.List;

public interface IAgenceServices {
    Agence addAgence(Agence agence);
    Agence getAgence(Long id);
    List<Agence> getAll();
    Agence affecterEmploye(Long agenceId, Long employeId);
    Agence desaffecterEmploye(Long agenceId, Long employeId);
    Agence affecterVehicule(Long agenceId, Long vehiculeId);
    Agence desaffecterVehicule(Long agenceId, Long vehiculeId);
    Vehicule transfererVehicule(Long vehiculeId, Long agenceCibleId);
}
