package ust.servicetool.service.root.domain.request.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
// @AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestErrorParamDto extends BaseEntityErrorParamDto {
}
