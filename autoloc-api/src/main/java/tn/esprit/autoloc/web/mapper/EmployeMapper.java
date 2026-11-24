package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDto;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = ReferenceMapper.class)
public interface EmployeMapper {

    @Mapping(source = "agence.idAgence", target = "agenceId")
    EmployeDto toDto(Employe employe);

    @Mapping(source = "agenceId", target = "agence")
    Employe toEntity(EmployeDto dto);

    List<EmployeDto> toDtoList(List<Employe> employes);
}