package ust.servicetool.service.security.domain.registration.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum RegistrationExceptionCode implements ExceptionCode {

    TOKEN_IS_INVALID("SEC-UREG-001", "Token is invalid"),
    ;

    private final String code;
    private final String description;
}
