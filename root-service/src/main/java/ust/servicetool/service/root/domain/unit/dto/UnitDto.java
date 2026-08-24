package ust.servicetool.service.root.domain.unit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.time.ZonedDateTime;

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
    @NotBlank(message = "Unit's model must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String model;
    @NotNull(message = "Unit's year of production must not be empty",
            groups = {CreateGroup.class, UpdateGroup.class})
    @Min(value = 1900, message = "Unit's year of production must not be less than 1900",
            groups = {CreateGroup.class, UpdateGroup.class})
    private Integer yearOfProduction;
    private String description;
    private Boolean deleted;
    private UnitType type;

    @NotNull(message = "Unit's manufacturer must not be null",
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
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

    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}
