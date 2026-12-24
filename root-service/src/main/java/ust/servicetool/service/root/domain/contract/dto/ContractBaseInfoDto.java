package ust.servicetool.service.root.domain.contract.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractBaseInfoDto {

    @NotNull(message = "Contract's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    private String contractNumber;
    private UnitOwnershipType ownershipType;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private String description;
    private CompanyDto company;
}
