package ust.servicetool.common.services.amqp.domain.security.dto;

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
public class UserCredentialsDto {

    private Long userId;
    private boolean authEnabled;
    private String login;
    private String password;
    private String email;
    private Boolean sendMail;
    private Boolean generatePassword;
}
