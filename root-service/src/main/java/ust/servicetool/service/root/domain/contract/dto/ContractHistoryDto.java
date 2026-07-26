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

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private UnitOwnershipType ownershipType;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private UnitBaseInfoDto unit;
    private BaseInfoDto company;
    private BaseInfoDto location;
}
