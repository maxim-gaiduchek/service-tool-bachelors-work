package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.common.security.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private String email;
    private String phone;
    private Set<Role> roles;
    private Role currentRole;
    private Map<AvatarSize, String> avatars;
    private Boolean deleted;
}
