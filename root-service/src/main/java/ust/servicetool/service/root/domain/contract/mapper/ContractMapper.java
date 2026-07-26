package ust.servicetool.service.root.domain.contract.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractHistoryDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchRequestDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;
import ust.servicetool.service.root.domain.unit.mapper.UnitMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {UnitMapper.class})
public interface ContractMapper {

    @Mapping(target = "company", ignore = true)
    Contract toEntity(ContractDto contractDto);

    ContractDto toDto(Contract contract);

    ContractHistoryDto toHistoryDto(Contract contract);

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
