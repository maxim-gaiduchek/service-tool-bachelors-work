package ust.servicetool.service.security.domain.auth.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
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
public class UserAuthErrorParamDto extends BaseEntityErrorParamDto {

    private Long userId;
    private Boolean authEnabled;
}
