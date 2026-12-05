package esprit.tn.ranimcherni4cce2.services.impls;

import esprit.tn.ranimcherni4cce2.domain.Paiement;
import esprit.tn.ranimcherni4cce2.exception.ResourceNotFoundException;
import esprit.tn.ranimcherni4cce2.repository.IPaiementRepository;
import esprit.tn.ranimcherni4cce2.services.IPaiementServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaiementServices implements IPaiementServices {

    private final IPaiementRepository paiementRepository;

    @Override
    @Transactional(readOnly = true)
    public Paiement getPaiement(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Paiement> getAll() {
        return paiementRepository.findAll();
    }
}

