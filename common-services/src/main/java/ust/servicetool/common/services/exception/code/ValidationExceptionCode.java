package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ValidationExceptionCode implements ExceptionCode {

    INVALID_DTO("API-VLD-001", "Invalid DTO"),
    MALFORMED_REQUEST_BODY("API-VLD-002", "Request body is malformed or cannot be read"),
    INVALID_PARAMETER("API-VLD-003", "Parameter {} has an invalid value"),
    MISSING_PARAMETER("API-VLD-004", "Required parameter {} is missing"),
    ;

    private final String code;
    private final String description;
}
