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
public class SendAuthLinkEmailRequestDto extends EmailRequestDto {

    @NotBlank(message = "Credentials email request's token must not be empty")
    private String token;
}
