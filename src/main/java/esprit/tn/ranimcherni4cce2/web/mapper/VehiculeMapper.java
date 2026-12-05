package esprit.tn.ranimcherni4cce2.web.mapper;

import esprit.tn.ranimcherni4cce2.domain.Equipement;
import esprit.tn.ranimcherni4cce2.domain.Vehicule;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeRequestDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResponseDTO;
import esprit.tn.ranimcherni4cce2.web.dto.VehiculeResumeDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "nomAgence", source = "agence.nom")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    List<VehiculeResponseDTO> toDtoList(List<Vehicule> vehicules);

    @Mapping(target = "id", source = "idVehicule")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    void updateEntity(VehiculeRequestDTO dto, @MappingTarget Vehicule vehicule);

    default String toLibelle(Equipement equipement) {
        return equipement.getLibelle();
    }
}
