package tn.esprit.yomnazhaounia4cce10.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.yomnazhaounia4cce10.domain.Equipement;
import tn.esprit.yomnazhaounia4cce10.domain.Vehicule;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeRequestDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResponseDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResumeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    // 1. Entité -> DTO détaillé
    @Mapping(source = "idVehicule", target = "id")
    @Mapping(source = "agence.nom", target = "agenceNom")
    @Mapping(source = "equipements", target = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    // 2. Entité -> DTO résumé
    @Mapping(source = "idVehicule", target = "id")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    // 3. DTO -> Entité
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    // 4. Conversion d'un élément de la collection d'équipements
    default String toLibelle(Equipement equipement) {
        return equipement.getLibelle();
    }
}