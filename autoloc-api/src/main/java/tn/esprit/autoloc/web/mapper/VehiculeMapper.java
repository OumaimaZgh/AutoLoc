package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = ReferenceMapper.class)
public interface VehiculeMapper {

    @Mapping(source = "agence.idAgence", target = "agenceId")
    VehiculeDto toDto(Vehicule vehicule);

    @Mapping(source = "agenceId", target = "agence")
    Vehicule toEntity(VehiculeDto dto);

    List<VehiculeDto> toDtoList(List<Vehicule> vehicules);
}