package esprit.tn.ranimcherni4cce2.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long idAgence;

    private String nom;
    private String ville;
    private String adresse;
    private String telephone;

    @JsonIgnoreProperties("agence")
    @OneToMany(mappedBy = "agence")
    private Set<Employe> employes = new HashSet<>();

    @JsonIgnoreProperties("agence")
    @OneToMany(mappedBy = "agence")
    private Set<Vehicule> vehicules = new HashSet<>();

    // Méthodes de synchronisation bidirectionnelle
    public void addEmploye(Employe employe) {
        if (this.employes == null) {
            this.employes = new HashSet<>();
        }
        this.employes.add(employe);
        employe.setAgence(this);
    }

    public void removeEmploye(Employe employe) {
        if (this.employes != null) {
            this.employes.remove(employe);
        }
        employe.setAgence(null);
    }

    public void addVehicule(Vehicule vehicule) {
        if (this.vehicules == null) {
            this.vehicules = new HashSet<>();
        }
        this.vehicules.add(vehicule);
        vehicule.setAgence(this);
    }

    public void removeVehicule(Vehicule vehicule) {
        if (this.vehicules != null) {
            this.vehicules.remove(vehicule);
        }
        vehicule.setAgence(null);
    }
}
