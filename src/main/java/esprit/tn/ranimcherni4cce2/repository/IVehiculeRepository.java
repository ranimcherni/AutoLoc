package esprit.tn.ranimcherni4cce2.repository;

import esprit.tn.ranimcherni4cce2.domain.CategorieVehicule;
import esprit.tn.ranimcherni4cce2.domain.StatutVehicule;
import esprit.tn.ranimcherni4cce2.domain.Vehicule;
import esprit.tn.ranimcherni4cce2.web.dto.NbVehiculesAgenceDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ==================== Keywords ====================

    // K1 : véhicules d'une marque
    List<Vehicule> findByMarque(String marque);

    // K2 : véhicules d'une catégorie et d'un statut
    List<Vehicule> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    // K3 : tarif entre min et max, trié par tarif croissant
    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    // K4 : modèle contenant un mot-clé (insensible à la casse)
    List<Vehicule> findByModeleContainingIgnoreCase(String motCle);

    // K5 : véhicules appartenant à une liste de catégories
    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    // K6 : immatriculation déjà existante
    boolean existsByImmatriculation(String immatriculation);

    // K7 : nombre de véhicules par statut
    long countByStatut(StatutVehicule statut);

    // K8 : les 3 véhicules les moins chers
    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();

    // K9 : véhicules d'une agence
    List<Vehicule> findByAgenceIdAgence(Long agenceId);

    // K10 : véhicules sans agence
    List<Vehicule> findByAgenceIsNull();

    // ==================== Jointures JPQL ====================

    // J1 : véhicules des agences d'une ville
    @Query("SELECT v FROM Vehicule v JOIN v.agence a WHERE a.ville = :ville")
    List<Vehicule> findByVilleAgence(@Param("ville") String ville);

    // J2 : véhicules possédant un équipement
    @Query("SELECT v FROM Vehicule v JOIN v.equipements e WHERE e.libelle = :libelle")
    List<Vehicule> findByEquipementLibelle(@Param("libelle") String libelle);

    // J3 : véhicules ayant au moins N équipements
    @Query("SELECT v FROM Vehicule v JOIN v.equipements e GROUP BY v HAVING COUNT(e) >= :nb")
    List<Vehicule> findByNbEquipementsMin(@Param("nb") long nb);

    // J4 : véhicules réservés par un client
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.reservations r WHERE r.client.idClient = :clientId")
    List<Vehicule> findReservesParClient(@Param("clientId") Long clientId);

    // J5 : véhicules jamais réservés
    @Query("SELECT v FROM Vehicule v WHERE v.reservations IS EMPTY")
    List<Vehicule> findJamaisReserves();

    // J6 : véhicules en maintenance à une date donnée
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.maintenances m WHERE :date BETWEEN m.dateDebut AND m.dateFin")
    List<Vehicule> findEnMaintenanceLe(@Param("date") LocalDate date);

    // J7 : véhicule avec son agence et ses équipements (fetch join)
    @Query("SELECT DISTINCT v FROM Vehicule v LEFT JOIN FETCH v.agence LEFT JOIN FETCH v.equipements WHERE v.idVehicule = :id")
    Optional<Vehicule> findByIdWithAgenceAndEquipements(@Param("id") Long id);

    // J8 : nombre de véhicules par agence
    @Query("SELECT new esprit.tn.ranimcherni4cce2.web.dto.NbVehiculesAgenceDTO(a.nom, COUNT(v)) " +
            "FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom")
    List<NbVehiculesAgenceDTO> countVehiculesParAgence();
}
