package ust.servicetool.service.root.domain.contract.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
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
public class ContractErrorParamDto extends BaseEntityErrorParamDto {

    private String contractNumber;
    private UnitOwnershipType ownershipType;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private String description;
    private NamedBaseEntityErrorParamDto company;
}
