package ust.servicetool.service.root.domain.contract.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractHistoryDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchRequestDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.mapper.UnitMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.Comparator;
import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {UnitMapper.class})
public interface ContractMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "contractNumber", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "units", ignore = true)
    Contract toEntity(ContractDto contractDto);

    ContractDto toDto(Contract contract);

    @Mapping(target = "units", source = "units", qualifiedByName = "toSortedUnitHistoryDtos")
    ContractHistoryDto toHistoryDto(Contract contract);

    @Named("toUnitHistoryDto")
    UnitBaseInfoDto toUnitHistoryDto(Unit unit);

    @Named("toSortedUnitHistoryDtos")
    default List<UnitBaseInfoDto> toSortedUnitHistoryDtos(List<Unit> units) {
        return units.stream()
                .sorted(Comparator.comparing(BaseEntity::getId))
                .map(this::toUnitHistoryDto)
                .toList();
    }

    ContractFilter requestToFilter(ContractSearchRequestDto requestDto);

    ContractSearchResultDto toSearchResultDto(Iterable<Contract> contracts, Integer currentPage,
                                              Integer totalPages, Long totalMatches);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "ownershipType", source = "ownershipType")
    @Mapping(target = "contractStartDate", source = "contractStartDate")
    @Mapping(target = "contractEndDate", source = "contractEndDate")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Contract contract, ContractDto contractDto);
}
