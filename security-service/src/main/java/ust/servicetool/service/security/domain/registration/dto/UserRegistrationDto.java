package ust.servicetool.service.security.domain.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.security.constant.PasswordConstants;
import ust.servicetool.service.security.domain.registration.validation.group.RegistrationInfoFetchGroup;
import ust.servicetool.service.security.domain.registration.validation.group.RegisterUserGroup;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserRegistrationDto {

    @NotBlank(message = "Registration token must not be empty",
            groups = {RegistrationInfoFetchGroup.class, RegisterUserGroup.class})
    private String token;
    @NotBlank(message = "Registration password must not be empty", groups = {RegisterUserGroup.class})
    @Size(min = PasswordConstants.MIN_PASSWORD_LENGTH, message = PasswordConstants.MIN_PASSWORD_LENGTH_MESSAGE,
            groups = {RegisterUserGroup.class})
    @Pattern(regexp = PasswordConstants.PASSWORD_REGEX, message = PasswordConstants.PASSWORD_REGEX_MESSAGE,
            groups = {RegisterUserGroup.class})
    private String password;
}
