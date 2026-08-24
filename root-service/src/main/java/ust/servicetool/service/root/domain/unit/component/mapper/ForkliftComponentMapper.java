package ust.servicetool.service.root.domain.unit.component.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentHistoryDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
import ust.servicetool.service.root.domain.unit.component.filter.ForkliftComponentFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ust.servicetool.service.root.domain.unit.mapper.UnitMapper;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {LocationMapper.class, ContractMapper.class, UnitMapper.class})
public interface ForkliftComponentMapper {

    ForkliftComponentDto toDto(ForkliftComponent forklift);

    List<ForkliftComponentDto> toDtos(List<ForkliftComponent> forklifts);

    ForkliftComponent toEntity(ForkliftComponentDto forkliftDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "model", source = "model")
    @Mapping(target = "yearOfProduction", source = "yearOfProduction")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget ForkliftComponent forkliftToUpdate, ForkliftComponentDto forkliftUpdateFrom);

    ForkliftComponentFilter requestToFilter(ForkliftComponentSearchRequestDto searchRequestDto);

    ForkliftComponentSearchResultDto toSearchResultDto(Iterable<ForkliftComponent> forkliftComponents, Integer currentPage,
                                                       Integer totalPages, Long totalMatches);

    ForkliftComponentHistoryDto toHistoryDto(ForkliftComponent forkliftComponent);
}
