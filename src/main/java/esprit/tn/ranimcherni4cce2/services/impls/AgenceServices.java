package esprit.tn.ranimcherni4cce2.services.impls;

import esprit.tn.ranimcherni4cce2.domain.Agence;
import esprit.tn.ranimcherni4cce2.domain.Employe;
import esprit.tn.ranimcherni4cce2.domain.Vehicule;
import esprit.tn.ranimcherni4cce2.exception.BusinessRuleException;
import esprit.tn.ranimcherni4cce2.exception.ResourceNotFoundException;
import esprit.tn.ranimcherni4cce2.repository.IAgenceRepository;
import esprit.tn.ranimcherni4cce2.repository.IEmployeRepository;
import esprit.tn.ranimcherni4cce2.repository.IVehiculeRepository;
import esprit.tn.ranimcherni4cce2.services.IAgenceServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServices implements IAgenceServices {

    private final IAgenceRepository agenceRepository;
    private final IEmployeRepository employeRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public Agence addAgence(Agence agence) {
        agence.setIdAgence(null);
        return agenceRepository.save(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public Agence getAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> getAll() {
        return agenceRepository.findAll();
    }

    @Override
    @Transactional
    public Agence affecterEmploye(Long agenceId, Long employeId) {
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", employeId));

        if (employe.getAgence() != null) {
            if (employe.getAgence().getIdAgence().equals(agenceId)) {
                throw new BusinessRuleException("L'employé est déjà affecté à cette agence.");
            }
            throw new BusinessRuleException("L'employé est déjà affecté à une autre agence.");
        }

        agence.addEmploye(employe);
        return agence;
    }

    @Override
    @Transactional
    public Agence desaffecterEmploye(Long agenceId, Long employeId) {
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", employeId));

        if (employe.getAgence() == null || !employe.getAgence().getIdAgence().equals(agenceId)) {
            throw new BusinessRuleException("L'employé n'est pas affecté à cette agence.");
        }

        agence.removeEmploye(employe);
        return agence;
    }

    @Override
    @Transactional
    public Agence affecterVehicule(Long agenceId, Long vehiculeId) {
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));

        if (vehicule.getAgence() != null) {
            if (vehicule.getAgence().getIdAgence().equals(agenceId)) {
                throw new BusinessRuleException("Le véhicule est déjà affecté à cette agence.");
            }
            throw new BusinessRuleException("Le véhicule est déjà affecté à une autre agence (utilisez le transfert).");
        }

        agence.addVehicule(vehicule);
        return agence;
    }

    @Override
    @Transactional
    public Agence desaffecterVehicule(Long agenceId, Long vehiculeId) {
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));

        if (vehicule.getAgence() == null || !vehicule.getAgence().getIdAgence().equals(agenceId)) {
            throw new BusinessRuleException("Le véhicule n'est pas affecté à cette agence.");
        }

        agence.removeVehicule(vehicule);
        return agence;
    }

    @Override
    @Transactional
    public Vehicule transfererVehicule(Long vehiculeId, Long agenceCibleId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));

        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }

        Agence cible = agenceRepository.findById(agenceCibleId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceCibleId));

        cible.addVehicule(vehicule);
        return vehicule;
    }
}
