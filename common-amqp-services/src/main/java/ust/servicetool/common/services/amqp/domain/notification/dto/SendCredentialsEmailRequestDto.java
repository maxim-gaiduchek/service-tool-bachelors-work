package ust.servicetool.common.services.amqp.domain.notification.dto;

import jakarta.validation.constraints.NotBlank;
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
public class SendCredentialsEmailRequestDto extends EmailRequestDto {

    @NotBlank(message = "Credentials email request's login must not be empty")
    private String login;
    @NotBlank(message = "Credentials email request's password must not be empty")
    private String password;
}
