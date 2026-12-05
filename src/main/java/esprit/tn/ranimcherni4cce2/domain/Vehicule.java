package esprit.tn.ranimcherni4cce2.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vehicule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long idVehicule;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(nullable = false, length = 50)
    private String marque;

    @Column(nullable = false, length = 50)
    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategorieVehicule categorie;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifJournalier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutVehicule statut;

    @JsonIgnoreProperties({"vehicules", "employes"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_agence")
    private Agence agence;

    @JsonIgnoreProperties("vehicule")
    @OneToMany(mappedBy = "vehicule")
    private Set<Reservation> reservations = new HashSet<>();

    @JsonIgnoreProperties("vehicule")
    @OneToMany(mappedBy = "vehicule")
    private Set<Maintenance> maintenances = new HashSet<>();

    @JsonIgnoreProperties("vehicules")
    @ManyToMany
    @JoinTable(
        name = "vehicule_equipement",
        joinColumns = @JoinColumn(name = "vehicule_id"),
        inverseJoinColumns = @JoinColumn(name = "equipement_id")
    )
    private Set<Equipement> equipements = new HashSet<>();

    // Méthodes de synchronisation bidirectionnelle
    public void addEquipement(Equipement equipement) {
        if (this.equipements == null) {
            this.equipements = new HashSet<>();
        }
        this.equipements.add(equipement);
        if (equipement.getVehicules() == null) {
            equipement.setVehicules(new HashSet<>());
        }
        equipement.getVehicules().add(this);
    }

    public void removeEquipement(Equipement equipement) {
        if (this.equipements != null) {
            this.equipements.remove(equipement);
        }
        if (equipement.getVehicules() != null) {
            equipement.getVehicules().remove(this);
        }
    }

    public void addMaintenance(Maintenance maintenance) {
        if (this.maintenances == null) {
            this.maintenances = new HashSet<>();
        }
        this.maintenances.add(maintenance);
        maintenance.setVehicule(this);
    }

    public void removeMaintenance(Maintenance maintenance) {
        if (this.maintenances != null) {
            this.maintenances.remove(maintenance);
        }
        maintenance.setVehicule(null);
    }
}
