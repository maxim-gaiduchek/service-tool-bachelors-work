package ust.servicetool.service.security.domain.recovery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.validation.annotation.Email;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PasswordRecoveryRequestDto {

    @Email
    @NotBlank(message = "Email must not be empty")
    private String email;
}
