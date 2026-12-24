package ust.servicetool.service.root.domain.unit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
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
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.customfield.constant.CustomFieldConstants;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.validation.group.ModelReferenceGroup;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitDto {

    @NotNull(message = "Unit's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Unit's serial number must not be empty",
            groups = {CreateGroup.class, UpdateGroup.class})
    private String serialNumber;
    @NotNull(message = "Unit's year of production must not be empty",
            groups = {CreateGroup.class, UpdateGroup.class})
    @Min(value = 1900, message = "Unit's year of production must not be less than 1900",
            groups = {CreateGroup.class, UpdateGroup.class})
    private Integer yearOfProduction;
    private String description;
    private Boolean deleted;
    private UnitType type;

    @NotNull(message = "Unit's model must not be null",
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = ModelReferenceGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = ModelReferenceGroup.class)
    @Valid
    private ModelDto model;
    private ManufacturerDto manufacturer;
    @NotNull(message = "Unit's equipment type must not be null",
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private EquipmentTypeDto equipmentType;

    @NotNull(message = "Unit's location type must not be null",
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private LocationDto location;
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ContractBaseInfoDto contract;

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
