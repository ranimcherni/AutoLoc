package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.CategorieVehicule;
import esprit.tn.ranimcherni4cce2.domain.StatutVehicule;
import esprit.tn.ranimcherni4cce2.web.dto.NbVehiculesAgenceDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeRequestDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResponseDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeServices {

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteVehicule(Long id);

    VehiculeResponseDTO affecterEquipement(Long vehiculeId, Long equipementId);

    VehiculeResponseDTO desaffecterEquipement(Long vehiculeId, Long equipementId);

    VehiculeResponseDTO affecterAgence(Long vehiculeId, Long agenceId);

    VehiculeResponseDTO desaffecterAgence(Long vehiculeId, Long agenceId);

    VehiculeResponseDTO transfererVehicule(Long vehiculeId, Long agenceCibleId);

    // Keywords
    List<VehiculeResponseDTO> findByMarque(String marque);

    List<VehiculeResponseDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResponseDTO> findByTarifEntre(BigDecimal min, BigDecimal max);

    List<VehiculeResponseDTO> findByModeleContenant(String motCle);

    List<VehiculeResponseDTO> findByCategories(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResponseDTO> findTop3MoinsChers();

    List<VehiculeResponseDTO> findByAgence(Long agenceId);

    List<VehiculeResponseDTO> findSansAgence();

    // Jointures
    List<VehiculeResponseDTO> findByVilleAgence(String ville);

    List<VehiculeResponseDTO> findByEquipement(String libelle);

    List<VehiculeResponseDTO> findByNbEquipementsMin(long nb);

    List<VehiculeResponseDTO> findReservesParClient(Long clientId);

    List<VehiculeResponseDTO> findJamaisReserves();

    List<VehiculeResponseDTO> findEnMaintenanceLe(LocalDate date);

    List<NbVehiculesAgenceDTO> countVehiculesParAgence();
}
