package ust.servicetool.service.root.domain.general.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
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
public class ManufacturerErrorParamDto extends NamedBaseEntityErrorParamDto {

    private UnitType unitType;
}
