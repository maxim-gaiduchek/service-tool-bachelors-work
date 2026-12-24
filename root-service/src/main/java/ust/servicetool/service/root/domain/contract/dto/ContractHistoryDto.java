package ust.servicetool.service.root.domain.contract.dto;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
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
public class ContractHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String contractNumber;
    private UnitOwnershipType ownershipType;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private String description;
    private List<UnitBaseInfoDto> units;
    private BaseInfoDto company;
    private BaseInfoDto location;
}
