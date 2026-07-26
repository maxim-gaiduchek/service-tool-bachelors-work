package ust.servicetool.service.root.domain.user.exception.dto;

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
public class UserErrorParamDto extends BaseEntityErrorParamDto {

    private String firstName;
    private String lastName;
    private String middleName;
}
