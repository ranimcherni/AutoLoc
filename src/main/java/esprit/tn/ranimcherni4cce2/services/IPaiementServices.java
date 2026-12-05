package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Paiement;

import java.util.List;

public interface IPaiementServices {
    Paiement getPaiement(Long id);
    List<Paiement> getAll();
}

