package ust.servicetool.service.root.domain.general.exception.dto.param;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ModelErrorParamDto extends NamedBaseEntityErrorParamDto {

    private ManufacturerErrorParamDto manufacturer;
}
