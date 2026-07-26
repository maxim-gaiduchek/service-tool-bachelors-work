package ust.servicetool.service.root.domain.contract.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.ZonedDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractDto {

    @NotNull(message = "Contract's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotNull(message = "Contract's ownership type must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    private UnitOwnershipType ownershipType;
    @NotNull(message = "Contract's start date must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private String description;

    @NotNull(message = "Contract's company must not be null", groups = {CreateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private CompanyDto company;

    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}
