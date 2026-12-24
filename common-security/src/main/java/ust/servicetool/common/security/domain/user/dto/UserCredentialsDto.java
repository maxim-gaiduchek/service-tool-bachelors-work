package ust.servicetool.common.security.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.security.constant.PasswordConstants;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.validation.group.CreateUserAuthGroup;
import ust.servicetool.common.security.domain.user.validation.group.UpdateUserAuthGroup;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode
public class UserCredentialsDto {

    @NotNull(message = "User credential's type must not be null",
            groups = {CreateGroup.class, CreateUserAuthGroup.class})
    private UserRegistrationType registrationType;
    @NotNull(message = "User credential's user id must not be null",
            groups = {CreateUserAuthGroup.class})
    private Long userId;
    @NotBlank(message = "User credential's login must not be empty",
            groups = {CreateGroup.class, CreateUserAuthGroup.class})
    private String login;
    @NotBlank(message = "User credential's email must not be empty",
            groups = {CreateUserAuthGroup.class})
    @Email(message = "User credential's email is invalid",
            groups = {CreateGroup.class, CreateUserAuthGroup.class})
    private String email;
    @Size(min = PasswordConstants.MIN_PASSWORD_LENGTH, message = PasswordConstants.MIN_PASSWORD_LENGTH_MESSAGE,
            groups = {CreateGroup.class, CreateUserAuthGroup.class})
    @Pattern(regexp = PasswordConstants.PASSWORD_REGEX, message = PasswordConstants.PASSWORD_REGEX_MESSAGE,
            groups = {CreateGroup.class, CreateUserAuthGroup.class})
    private String password;
    private Boolean generatePassword;
    private Boolean sendMail;
    @NotNull(message = "User credential's auth enabled flag must not be null",
            groups = {UpdateGroup.class, UpdateUserAuthGroup.class})
    private Boolean authEnabled;
}
