package ust.servicetool.service.root.domain.request.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestStatusErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestTypeErrorParamDto;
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
public class ServiceRequestErrorParamDto extends BaseEntityErrorParamDto {

    private ServiceRequestTypeErrorParamDto requestType;
    private ServiceRequestStatusErrorParamDto requestStatus;
}
