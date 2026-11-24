package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDto;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = ReferenceMapper.class)
public interface ReservationMapper {

    @Mapping(source = "vehicule.idVehicule", target = "vehiculeId")
    @Mapping(source = "client.idClient", target = "clientId")
    @Mapping(source = "contrat.idContrat", target = "contratId")
    ReservationDto toDto(Reservation reservation);

    @Mapping(source = "vehiculeId", target = "vehicule")
    @Mapping(source = "clientId", target = "client")
    @Mapping(source = "contratId", target = "contrat")
    Reservation toEntity(ReservationDto dto);

    List<ReservationDto> toDtoList(List<Reservation> reservations);
}