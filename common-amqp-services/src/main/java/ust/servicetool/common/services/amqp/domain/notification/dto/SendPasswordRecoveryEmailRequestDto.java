package ust.servicetool.common.services.amqp.domain.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class SendPasswordRecoveryEmailRequestDto extends EmailRequestDto {

    @NotBlank(message = "Password recovery email request's token must not be empty")
    private String token;
    @NotNull(message = "Password recovery email request's validity days must not be null")
    @Positive(message = "Password recovery email request's validity days must be positive")
    private Long validityDays;
}
