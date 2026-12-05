package esprit.tn.ranimcherni4cce2.services.impls;

import esprit.tn.ranimcherni4cce2.domain.Agence;
import esprit.tn.ranimcherni4cce2.domain.Equipement;
import esprit.tn.ranimcherni4cce2.exception.BusinessRuleException;
import esprit.tn.ranimcherni4cce2.exception.ResourceNotFoundException;
import esprit.tn.ranimcherni4cce2.repository.IAgenceRepository;
import esprit.tn.ranimcherni4cce2.repository.IEquipementRepository;
import esprit.tn.ranimcherni4cce2.services.IEquipementServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipementServices implements IEquipementServices {

    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;

    @Override
    @Transactional
    public Equipement addEquipement(Equipement equipement) {
        equipement.setIdEquipement(null);
        return equipementRepository.save(equipement);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipement getEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> getAll() {
        return equipementRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteEquipement(Long id) {
        if (!equipementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        equipementRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Equipement affecterAgence(Long equipementId, Long agenceId) {
        Equipement equipement = equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", equipementId));
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));

        if (equipement.getAgence() != null) {
            if (equipement.getAgence().getIdAgence().equals(agenceId)) {
                throw new BusinessRuleException("L'équipement est déjà affecté à cette agence.");
            }
            throw new BusinessRuleException("L'équipement est déjà affecté à une autre agence.");
        }

        equipement.setAgence(agence);
        return equipementRepository.save(equipement);
    }

    @Override
    @Transactional
    public Equipement desaffecterAgence(Long equipementId, Long agenceId) {
        Equipement equipement = equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", equipementId));

        if (equipement.getAgence() == null) {
            throw new BusinessRuleException("Cet équipement n'est affecté à aucune agence.");
        }

        if (agenceId != null && !equipement.getAgence().getIdAgence().equals(agenceId)) {
            throw new BusinessRuleException("L'équipement n'est pas affecté à l'agence spécifiée.");
        }

        equipement.setAgence(null);
        return equipementRepository.save(equipement);
    }
}

