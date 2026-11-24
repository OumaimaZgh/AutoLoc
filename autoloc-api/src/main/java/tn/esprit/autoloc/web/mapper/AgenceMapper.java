package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = {EmployeMapper.class, VehiculeMapper.class})
public interface AgenceMapper {

    AgenceDto toDto(Agence agence);

    @Mapping(target = "effectif", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employees", defaultExpression = "java(new java.util.HashSet<>())")
    Agence toEntity(AgenceDto dto);

    List<AgenceDto> toDtoList(List<Agence> agences);
}