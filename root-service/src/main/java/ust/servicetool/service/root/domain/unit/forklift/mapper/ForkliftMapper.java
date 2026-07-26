package ust.servicetool.service.root.domain.unit.forklift.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.component.mapper.ForkliftComponentMapper;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftFullInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftHistoryDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchRequestDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import ust.servicetool.service.root.domain.unit.forklift.filter.ForkliftFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {ForkliftComponentMapper.class, LocationMapper.class, ContractMapper.class})
public interface ForkliftMapper {

    ForkliftDto toDto(Forklift forklift);

    ForkliftHistoryDto toHistoryDto(Forklift forklift);

    ForkliftFullInfoDto toFullInfoDto(Forklift forklift);

    List<ForkliftDto> toDtos(List<Forklift> forklifts);

    Forklift toEntity(ForkliftDto forkliftDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "model", source = "model")
    @Mapping(target = "yearOfProduction", source = "yearOfProduction")
    @Mapping(target = "operatingHours", source = "operatingHours")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Forklift forkliftToUpdate, ForkliftDto forkliftUpdateFrom);

    ForkliftFilter requestToFilter(ForkliftSearchRequestDto searchRequestDto);

    ForkliftSearchResultDto toSearchResultDto(Iterable<Forklift> forklifts, Integer currentPage,
                                              Integer totalPages, Long totalMatches);
}
