package ust.servicetool.service.security.domain.recovery.dto;

import jakarta.validation.constraints.NotBlank;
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
public class PasswordRecoveryTokenDto {

    @NotBlank(message = "Token must not be empty")
    private String token;
}
