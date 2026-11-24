package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDto;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = ReferenceMapper.class)
public interface MaintenanceMapper {

    @Mapping(source = "vehicule.idVehicule", target = "vehiculeId")
    MaintenanceDto toDto(Maintenance maintenance);

    @Mapping(source = "vehiculeId", target = "vehicule")
    Maintenance toEntity(MaintenanceDto dto);

    List<MaintenanceDto> toDtoList(List<Maintenance> maintenances);
}