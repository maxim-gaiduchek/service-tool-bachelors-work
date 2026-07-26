package ust.servicetool.service.root.domain.request.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ServiceRequestExceptionCode implements ExceptionCode {

    REQUEST_DOES_NOT_EXIST("ROOT-SREQ-001", "Service request with id {} does not exist"),
    REQUEST_MUST_BE_CLOSED_BY_CLOSING_STATUS("ROOT-SREQ-002", "To close service request {}, service request status must be closing (SUCCESSFUL or CANCEL), but got {}"),
    REQUEST_CANNOT_BE_CREATED_FOR_UNIT_TYPE("ROOT-SREQ-003", "Service request cannot be created for unit {} with type {}"),
    ;

    private final String code;
    private final String description;
}
