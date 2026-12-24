package ust.servicetool.service.root.domain.contract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.validation.group.ContractUpdateUnitsGroup;
import ust.servicetool.service.root.domain.customfield.constant.CustomFieldConstants;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractDto {

    @NotNull(message = "Contract's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Contract's number must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @Size(max = 255, message = "Contract's number must be at most 255 characters long",
            groups = {CreateGroup.class, UpdateGroup.class})
    private String contractNumber;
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
    @ConvertGroup(from = ContractUpdateUnitsGroup.class, to = IdRequiredGroup.class)
    @Valid
    private List<UnitBaseInfoDto> units; // TODO do something with it

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Size(max = CustomFieldConstants.MAX_CUSTOM_FIELDS, message = CustomFieldConstants.MAX_CUSTOM_FIELDS_MESSAGE,
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = Default.class)
    @ConvertGroup(from = UpdateGroup.class, to = Default.class)
    @Valid
    private List<@NotNull(message = CustomFieldConstants.CUSTOM_FIELD_REQUIRED_MESSAGE,
            groups = {CreateGroup.class, UpdateGroup.class})
            CustomFieldDto> customFields;

    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}
