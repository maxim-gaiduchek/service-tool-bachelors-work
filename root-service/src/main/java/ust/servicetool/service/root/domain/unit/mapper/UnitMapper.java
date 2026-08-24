package ust.servicetool.service.root.domain.unit.mapper;

import org.mapstruct.Mapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {LocationMapper.class})
public interface UnitMapper {

    UnitDto toDto(Unit unit);

    UnitBaseInfoDto toBaseInfoDto(Unit unit);
}
