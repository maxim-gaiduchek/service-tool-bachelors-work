package ust.servicetool.service.root.domain.general.exception.dto.param;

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
public class EquipmentTypeErrorParamDto extends BaseEntityWithNamesErrorParamDto {

    private UnitType unitType;
}
