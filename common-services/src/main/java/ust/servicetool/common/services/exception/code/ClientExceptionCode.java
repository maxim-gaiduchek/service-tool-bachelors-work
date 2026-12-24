package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ClientExceptionCode implements ExceptionCode {

    INVALID_SERVICE_RESPONSE("API-SRV-001", "Service {} returned an invalid response"),
    INTERNAL_REQUEST_REJECTED("API-SRV-002", "Internal request to service {} was rejected"),
    SERVICE_UNAVAILABLE("API-SRV-003", "Service {} is unavailable"),
    ;

    private final String code;
    private final String description;
}
