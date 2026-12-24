package ust.servicetool.service.root.domain.location.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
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
public class LocationErrorParamDto extends NamedBaseEntityErrorParamDto {

    private NamedBaseEntityErrorParamDto region;
    private NamedBaseEntityErrorParamDto company;
}
