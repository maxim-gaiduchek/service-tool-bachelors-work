package ust.servicetool.service.root.domain.contract.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractSearchRequestDto extends BaseSearchRequestDto {

    private String contractNumber;
    private List<UnitOwnershipType> ownershipTypes;
    private LocalDate contractStartDateMin;
    private LocalDate contractStartDateMax;
    private LocalDate contractEndDateMin;
    private LocalDate contractEndDateMax;
    private List<Long> companyIds;
}
