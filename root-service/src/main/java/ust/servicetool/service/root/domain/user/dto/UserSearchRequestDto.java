package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UserSearchRequestDto extends BaseSearchRequestDto {

    protected List<Sex> sexes;
    protected String email;
    protected String phone;
    protected List<Role> roles;
    @Builder.Default
    protected Boolean deleted = false;
}
