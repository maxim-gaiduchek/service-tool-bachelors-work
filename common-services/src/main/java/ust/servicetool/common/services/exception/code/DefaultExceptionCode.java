package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum DefaultExceptionCode implements ExceptionCode {

    UNHANDLED_ERROR("API-ERR-001", "Unhandled error occurred"),
    ;

    private final String code;
    private final String description;
}
