package ust.servicetool.service.security.domain.auth.dto;

import ust.servicetool.common.security.domain.user.dto.UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserAuthDto {

    private String login;
    private UserDto user;
}
