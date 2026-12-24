package ust.servicetool.service.security.domain.recovery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.security.constant.PasswordConstants;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PasswordRecoveryPasswordDto {

    @NotBlank(message = "Token must not be empty")
    private String token;
    @NotBlank(message = "Password must not be empty")
    @Size(min = PasswordConstants.MIN_PASSWORD_LENGTH, message = PasswordConstants.MIN_PASSWORD_LENGTH_MESSAGE)
    @Pattern(regexp = PasswordConstants.PASSWORD_REGEX, message = PasswordConstants.PASSWORD_REGEX_MESSAGE)
    private String password;
}
