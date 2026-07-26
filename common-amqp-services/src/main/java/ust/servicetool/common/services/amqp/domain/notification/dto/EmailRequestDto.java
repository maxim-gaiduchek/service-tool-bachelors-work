package ust.servicetool.common.services.amqp.domain.notification.dto;

import ust.servicetool.common.services.validation.annotation.Email;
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
public class EmailRequestDto {

    @NotBlank(message = "Email request's email must not be empty")
    @Email(message = "Email request's email must have valid form")
    private String to;
}
