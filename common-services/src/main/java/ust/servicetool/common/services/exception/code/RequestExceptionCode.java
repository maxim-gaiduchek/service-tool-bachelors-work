package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum RequestExceptionCode implements ExceptionCode {

    METHOD_NOT_SUPPORTED("API-REQ-001", "Request method {} is not supported"),
    MEDIA_TYPE_NOT_SUPPORTED("API-REQ-002", "Content type {} is not supported"),
    MEDIA_TYPE_NOT_ACCEPTABLE("API-REQ-003", "Requested media type is not acceptable"),
    RESOURCE_NOT_FOUND("API-REQ-004", "Requested resource does not exist"),
    REQUEST_TIMEOUT("API-REQ-005", "Request processing timed out"),
    PAYLOAD_TOO_LARGE("API-REQ-006", "Uploaded file exceeds the maximum size of {}"),
    ;

    private final String code;
    private final String description;
}
