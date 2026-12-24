package ust.servicetool.service.root.domain.user.exception.dto.param;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UserErrorParamDto extends BaseEntityErrorParamDto {

    private String firstName;
    private String lastName;
    private String middleName;
    private Set<Role> roles;
    private Boolean deleted;
}
