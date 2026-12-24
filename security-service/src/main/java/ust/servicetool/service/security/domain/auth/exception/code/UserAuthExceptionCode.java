package ust.servicetool.service.security.domain.auth.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum UserAuthExceptionCode implements ExceptionCode {

    USER_AUTH_FOR_USER_DOES_NOT_EXIST("SEC-USAU-001", "User auth for user with id {} does not exist"),
    LOGIN_OR_PASSWORD_ARE_EMPTY("SEC-USAU-002", "Login or password are empty"),
    LOGIN_ALREADY_EXISTS("SEC-USAU-003", "Login already exists"),
    EMAIL_ALREADY_EXISTS("SEC-USAU-004", "Email already exists"),
    USER_AUTH_WITH_LOGIN_DOES_NOT_EXIST("SEC-USAU-005", "User auth with login {} does not exist"),
    USER_AUTH_WITH_EMAIL_DOES_NOT_EXIST("SEC-USAU-006", "User auth with email {} does not exist"),
    AUTH_ENABLED_IS_NULL("SEC-USAU-007", "Auth enabled is null"),
    ;

    private final String code;
    private final String description;
}
