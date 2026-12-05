package esprit.tn.ranimcherni4cce2.web.mapper;

import esprit.tn.ranimcherni4cce2.domain.*;
import esprit.tn.ranimcherni4cce2.web.dto.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DtoMapper {

    // ==================== AGENCE ====================

    public AgenceDto toAgenceDto(Agence agence) {
        if (agence == null) return null;
        AgenceDto dto = new AgenceDto();
        dto.setIdAgence(agence.getIdAgence());
        dto.setNom(agence.getNom());
        dto.setVille(agence.getVille());
        dto.setAdresse(agence.getAdresse());
        dto.setTelephone(agence.getTelephone());
        if (agence.getEmployes() != null) {
            dto.setNomsEmployes(agence.getEmployes().stream()
                    .map(e -> e.getPrenom() + " " + e.getNom())
                    .collect(Collectors.toList()));
        }
        if (agence.getVehicules() != null) {
            dto.setImmatriculationsVehicules(agence.getVehicules().stream()
                    .map(Vehicule::getImmatriculation)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public List<AgenceDto> toAgenceDto(List<Agence> agences) {
        if (agences == null) return Collections.emptyList();
        return agences.stream().map(this::toAgenceDto).collect(Collectors.toList());
    }

    public Agence toAgence(AgenceRequestDto dto) {
        if (dto == null) return null;
        Agence agence = new Agence();
        agence.setNom(dto.getNom());
        agence.setVille(dto.getVille());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());
        return agence;
    }

    // ==================== EMPLOYE ====================

    public EmployeDto toEmployeDto(Employe employe) {
        if (employe == null) return null;
        EmployeDto dto = new EmployeDto();
        dto.setIdEmploye(employe.getIdEmploye());
        dto.setNom(employe.getNom());
        dto.setPrenom(employe.getPrenom());
        dto.setRole(employe.getRole());
        if (employe.getAgence() != null) {
            dto.setNomAgence(employe.getAgence().getNom());
            dto.setIdAgence(employe.getAgence().getIdAgence());
        }
        return dto;
    }

    public List<EmployeDto> toEmployeDto(List<Employe> employes) {
        if (employes == null) return Collections.emptyList();
        return employes.stream().map(this::toEmployeDto).collect(Collectors.toList());
    }

    public Employe toEmploye(EmployeRequestDto dto) {
        if (dto == null) return null;
        Employe employe = new Employe();
        employe.setNom(dto.getNom());
        employe.setPrenom(dto.getPrenom());
        employe.setRole(dto.getRole());
        return employe;
    }

    // ==================== EQUIPEMENT ====================

    public EquipementDto toEquipementDto(Equipement equipement) {
        if (equipement == null) return null;
        EquipementDto dto = new EquipementDto();
        dto.setIdEquipement(equipement.getIdEquipement());
        dto.setLibelle(equipement.getLibelle());
        return dto;
    }

    public List<EquipementDto> toEquipementDto(List<Equipement> equipements) {
        if (equipements == null) return Collections.emptyList();
        return equipements.stream().map(this::toEquipementDto).collect(Collectors.toList());
    }

    public Equipement toEquipement(EquipementDto dto) {
        if (dto == null) return null;
        Equipement equipement = new Equipement();
        equipement.setLibelle(dto.getLibelle());
        return equipement;
    }

    // ==================== RESERVATION ====================

    public ReservationDto toReservationDto(Reservation reservation) {
        if (reservation == null) return null;
        ReservationDto dto = new ReservationDto();
        dto.setIdReservation(reservation.getIdReservation());
        dto.setDateDebut(reservation.getDateDebut());
        dto.setDateFin(reservation.getDateFin());
        dto.setStatut(reservation.getStatut());
        if (reservation.getVehicule() != null) {
            dto.setImmatriculationVehicule(reservation.getVehicule().getImmatriculation());
            dto.setIdVehicule(reservation.getVehicule().getIdVehicule());
        }
        if (reservation.getClient() != null) {
            dto.setNomClient(reservation.getClient().getPrenom() + " " + reservation.getClient().getNom());
            dto.setIdClient(reservation.getClient().getIdClient());
        }
        return dto;
    }

    public List<ReservationDto> toReservationDto(List<Reservation> reservations) {
        if (reservations == null) return Collections.emptyList();
        return reservations.stream().map(this::toReservationDto).collect(Collectors.toList());
    }

    // ==================== PAIEMENT ====================

    public PaiementDto toPaiementDto(Paiement paiement) {
        if (paiement == null) return null;
        PaiementDto dto = new PaiementDto();
        dto.setIdPaiement(paiement.getIdPaiement());
        dto.setMontant(paiement.getMontant());
        dto.setDatePaiement(paiement.getDatePaiement());
        dto.setModePaiement(paiement.getModePaiement());
        if (paiement.getContrat() != null) {
            dto.setIdContrat(paiement.getContrat().getIdContrat());
        }
        return dto;
    }

    // ==================== CONTRAT ====================

    public ContratDto toContratDto(Contrat contrat) {
        if (contrat == null) return null;
        ContratDto dto = new ContratDto();
        dto.setIdContrat(contrat.getIdContrat());
        dto.setDateSignature(contrat.getDateSignature());
        dto.setMontantTotal(contrat.getMontantTotal());
        dto.setValide(contrat.isValide());
        if (contrat.getReservation() != null) {
            dto.setIdReservation(contrat.getReservation().getIdReservation());
        }
        if (contrat.getPaiements() != null) {
            dto.setPaiements(contrat.getPaiements().stream()
                    .map(this::toPaiementDto)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public List<ContratDto> toContratDto(List<Contrat> contrats) {
        if (contrats == null) return Collections.emptyList();
        return contrats.stream().map(this::toContratDto).collect(Collectors.toList());
    }
}
