package ust.servicetool.service.security.domain.recovery.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum PasswordRecoveryExceptionCode implements ExceptionCode {

    TOKEN_IS_INVALID("SEC-PWRC-001", "Token is invalid"),
    ;

    private final String code;
    private final String description;
}
