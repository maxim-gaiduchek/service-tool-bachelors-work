package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.AuthenticationException;

@Getter
@Setter
public class AuthorizationException extends AuthenticationException {

    private ExceptionCode exceptionCode;

    public AuthorizationException(ExceptionCode exceptionCode) {
        super(exceptionCode.getDescription());
        this.exceptionCode = exceptionCode;
    }
}
