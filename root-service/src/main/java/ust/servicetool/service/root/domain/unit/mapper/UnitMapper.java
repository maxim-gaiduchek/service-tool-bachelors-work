package ust.servicetool.service.root.domain.unit.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;
import org.mapstruct.Mapper;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {LocationMapper.class, ContractMapper.class})
public interface UnitMapper {

    UnitDto toDto(Unit unit);

    UnitBaseInfoDto toBaseInfoDto(Unit unit);
}
