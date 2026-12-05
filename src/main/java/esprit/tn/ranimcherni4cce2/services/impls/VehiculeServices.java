package esprit.tn.ranimcherni4cce2.services.impls;

import esprit.tn.ranimcherni4cce2.domain.Agence;
import esprit.tn.ranimcherni4cce2.domain.CategorieVehicule;
import esprit.tn.ranimcherni4cce2.domain.Equipement;
import esprit.tn.ranimcherni4cce2.domain.StatutVehicule;
import esprit.tn.ranimcherni4cce2.domain.Vehicule;
import esprit.tn.ranimcherni4cce2.exception.BusinessRuleException;
import esprit.tn.ranimcherni4cce2.exception.ResourceNotFoundException;
import esprit.tn.ranimcherni4cce2.repository.IAgenceRepository;
import esprit.tn.ranimcherni4cce2.repository.IEquipementRepository;
import esprit.tn.ranimcherni4cce2.repository.IVehiculeRepository;
import esprit.tn.ranimcherni4cce2.services.IVehiculeServices;
import esprit.tn.ranimcherni4cce2.web.dto.NbVehiculesAgenceDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeRequestDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResponseDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResumeDTO;
import esprit.tn.ranimcherni4cce2.web.mapper.VehiculeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeServices implements IVehiculeServices {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Scheduled(cron = "0 0 8 2 * MON")
    public void alert() {
        log.info("alert");
    }

    // ==================== CRUD (DTO) ====================

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        Vehicule vehicule = vehiculeRepository.findByIdWithAgenceAndEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        if (vehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new BusinessRuleException("L'immatriculation " + dto.immatriculation() + " existe déjà.");
        }
        Agence agence = agenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.agenceId()));
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        agence.addVehicule(vehicule);
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto) {
        Vehicule vehicule = getVehicule(id);
        vehiculeMapper.updateEntity(dto, vehicule);
        if (vehicule.getAgence() == null || !vehicule.getAgence().getIdAgence().equals(dto.agenceId())) {
            Agence agence = agenceRepository.findById(dto.agenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.agenceId()));
            if (vehicule.getAgence() != null) {
                vehicule.getAgence().removeVehicule(vehicule);
            }
            agence.addVehicule(vehicule);
        }
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public void deleteVehicule(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    // ==================== Associations ====================

    @Override
    @Transactional
    public VehiculeResponseDTO affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = getVehicule(vehiculeId);
        Equipement equipement = equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", equipementId));

        boolean alreadyAssigned = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(equipementId));
        if (alreadyAssigned) {
            throw new BusinessRuleException("L'équipement est déjà affecté à ce véhicule.");
        }

        vehicule.addEquipement(equipement);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO desaffecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = getVehicule(vehiculeId);
        Equipement equipement = equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", equipementId));

        boolean exists = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(equipementId));
        if (!exists) {
            throw new BusinessRuleException("L'équipement n'est pas associé à ce véhicule.");
        }

        vehicule.removeEquipement(equipement);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO affecterAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = getVehicule(vehiculeId);
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));

        if (vehicule.getAgence() != null) {
            if (vehicule.getAgence().getIdAgence().equals(agenceId)) {
                throw new BusinessRuleException("Le véhicule est déjà affecté à cette agence.");
            }
            throw new BusinessRuleException("Le véhicule est déjà affecté à une autre agence (utilisez le transfert).");
        }

        agence.addVehicule(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO desaffecterAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = getVehicule(vehiculeId);

        if (vehicule.getAgence() == null) {
            throw new BusinessRuleException("Ce véhicule n'est affecté à aucune agence.");
        }
        if (agenceId != null && !vehicule.getAgence().getIdAgence().equals(agenceId)) {
            throw new BusinessRuleException("Le véhicule n'est pas affecté à l'agence spécifiée.");
        }

        vehicule.getAgence().removeVehicule(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO transfererVehicule(Long vehiculeId, Long agenceCibleId) {
        Vehicule vehicule = getVehicule(vehiculeId);
        Agence cible = agenceRepository.findById(agenceCibleId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceCibleId));

        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        cible.addVehicule(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    // ==================== Keywords ====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByMarque(String marque) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByModeleContenant(String motCle) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(String immatriculation) {
        return vehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findTop3MoinsChers() {
        return vehiculeMapper.toDtoList(vehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByAgenceIdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findSansAgence() {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByAgenceIsNull());
    }

    // ==================== Jointures ====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByVilleAgence(String ville) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByVilleAgence(ville));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByEquipement(String libelle) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByEquipementLibelle(libelle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findByNbEquipementsMin(long nb) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findByNbEquipementsMin(nb));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findReservesParClient(Long clientId) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findReservesParClient(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findJamaisReserves() {
        return vehiculeMapper.toDtoList(vehiculeRepository.findJamaisReserves());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findEnMaintenanceLe(LocalDate date) {
        return vehiculeMapper.toDtoList(vehiculeRepository.findEnMaintenanceLe(date));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> countVehiculesParAgence() {
        return vehiculeRepository.countVehiculesParAgence();
    }

    private Vehicule getVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
