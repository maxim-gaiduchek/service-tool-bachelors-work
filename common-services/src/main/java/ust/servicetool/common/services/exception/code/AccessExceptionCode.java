package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AccessExceptionCode implements ExceptionCode {

    INVALID_TOKEN("SEC-AUTH-001", "Invalid JWT"),
    EXPIRED_TOKEN("SEC-AUTH-002", "JWT is expired"),
    TOKEN_REQUIRED("SEC-AUTH-003", "A jwt token is required to access this resource"),
    ACCESS_DENIED("SEC-AUTH-004", "User does not have access to this resource"),
    X_API_KEY_REQUIRED("SEC-AUTH-005", "API key is required to access this resource"),
    INVALID_LOGIN_OR_PASSWORD("SEC-AUTH-006", "Invalid login or password"),
    INVALID_CSRF_TOKEN("SEC-AUTH-007", "CSRF token is missing or invalid"),
    ;

    private final String code;
    private final String description;
}
