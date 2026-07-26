package ust.servicetool.service.root.domain.unit.exception.param.dto;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
import ust.servicetool.service.root.domain.exception.dto.param.BaseEntityWithNamesErrorParamDto;
import ust.servicetool.service.root.domain.unit.UnitType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitErrorParamDto extends BaseEntityErrorParamDto {

    private String serialNumber;
    private String model;
    private UnitType unitType;
    private NamedBaseEntityErrorParamDto manufacturer;
    private BaseEntityWithNamesErrorParamDto equipmentType;
}
