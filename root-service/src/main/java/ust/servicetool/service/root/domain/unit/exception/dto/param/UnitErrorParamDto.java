package ust.servicetool.service.root.domain.unit.exception.dto.param;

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
    private NamedBaseEntityErrorParamDto model;
    private UnitType unitType;
    private Boolean deleted;
    private NamedBaseEntityErrorParamDto manufacturer;
    private BaseEntityWithNamesErrorParamDto equipmentType;
}
