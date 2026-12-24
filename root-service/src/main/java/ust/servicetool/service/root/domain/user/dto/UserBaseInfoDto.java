package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserBaseInfoDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private List<Role> roles;
    private Map<AvatarSize, String> avatars;
    private Boolean deleted;
}
