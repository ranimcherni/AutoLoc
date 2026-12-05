package esprit.tn.ranimcherni4cce2.services.impls;

import esprit.tn.ranimcherni4cce2.domain.Contrat;
import esprit.tn.ranimcherni4cce2.domain.Paiement;
import esprit.tn.ranimcherni4cce2.domain.Reservation;
import esprit.tn.ranimcherni4cce2.exception.BusinessRuleException;
import esprit.tn.ranimcherni4cce2.exception.ResourceNotFoundException;
import esprit.tn.ranimcherni4cce2.repository.IContratRepository;
import esprit.tn.ranimcherni4cce2.repository.IReservationRepository;
import esprit.tn.ranimcherni4cce2.services.IContratServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServices implements IContratServices {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;

    @Override
    @Transactional
    public Contrat creerContrat(Long reservationId, Contrat contrat) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));

        if (reservation.getContrat() != null) {
            throw new BusinessRuleException("Cette réservation possède déjà un contrat.");
        }

        contrat.setIdContrat(null);

        // Validation atomique de chaque paiement pour garantir le rollback complet (Scénario 9)
        if (contrat.getPaiements() != null) {
            for (Paiement p : contrat.getPaiements()) {
                if (p.getMontant() == null || p.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BusinessRuleException("Paiement invalide : le montant doit être supérieur à zéro.");
                }
                p.setIdPaiement(null);
                p.setContrat(contrat);
            }
        }

        Contrat savedContrat = contratRepository.save(contrat);
        reservation.assignContrat(savedContrat);
        reservationRepository.save(reservation);
        return savedContrat;
    }

    @Override
    @Transactional
    public Contrat ajouterPaiement(Long contratId, Paiement paiement) {
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", contratId));

        if (paiement.getMontant() == null || paiement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Paiement invalide : le montant doit être supérieur à zéro.");
        }

        paiement.setIdPaiement(null);
        contrat.addPaiement(paiement);
        return contrat;
    }

    @Override
    @Transactional
    public Contrat retirerPaiement(Long contratId, Long paiementId) {
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", contratId));

        Paiement paiement = contrat.getPaiements().stream()
                .filter(p -> p.getIdPaiement().equals(paiementId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", paiementId));

        contrat.removePaiement(paiement);
        return contrat;
    }

    @Override
    @Transactional
    public void supprimerContrat(Long id) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));

        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }
        contratRepository.delete(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public Contrat getContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> getAll() {
        return contratRepository.findAll();
    }
}

