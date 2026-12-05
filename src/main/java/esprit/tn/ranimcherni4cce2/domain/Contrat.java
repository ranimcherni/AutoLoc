package esprit.tn.ranimcherni4cce2.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "contrat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long idContrat;

    private LocalDate dateSignature;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantTotal;

    private boolean valide;

    @JsonIgnoreProperties("contrat")
    @OneToOne(mappedBy = "contrat")
    private Reservation reservation;

    @JsonIgnoreProperties("contrat")
    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Paiement> paiements = new HashSet<>();

    // Méthodes de synchronisation bidirectionnelle
    public void addPaiement(Paiement paiement) {
        if (this.paiements == null) {
            this.paiements = new HashSet<>();
        }
        this.paiements.add(paiement);
        paiement.setContrat(this);
    }

    public void removePaiement(Paiement paiement) {
        if (this.paiements != null) {
            this.paiements.remove(paiement);
        }
        paiement.setContrat(null);
    }

    public void assignReservation(Reservation reservation) {
        this.reservation = reservation;
        if (reservation != null && reservation.getContrat() != this) {
            reservation.setContrat(this);
        }
    }
}
