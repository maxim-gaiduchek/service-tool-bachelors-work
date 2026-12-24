package ust.servicetool.service.security.domain.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.service.security.domain.auth.dto.UserAuthDto;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserRegistrationUserInfoDto {

    private UserAuthDto auth;
}
