package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Contrat;
import esprit.tn.ranimcherni4cce2.domain.Paiement;

import java.util.List;

public interface IContratServices {
    Contrat creerContrat(Long reservationId, Contrat contrat);
    Contrat ajouterPaiement(Long contratId, Paiement paiement);
    Contrat retirerPaiement(Long contratId, Long paiementId);
    void supprimerContrat(Long id);
    Contrat getContrat(Long id);
    List<Contrat> getAll();
}

