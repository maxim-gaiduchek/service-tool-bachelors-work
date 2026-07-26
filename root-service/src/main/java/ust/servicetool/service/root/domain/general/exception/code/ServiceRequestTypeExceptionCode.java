package ust.servicetool.service.root.domain.general.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ServiceRequestTypeExceptionCode implements ExceptionCode {

    TYPE_DOES_NOT_EXIST("ROOT-SRT-001", "Service request type with id {} does not exist"),
    TYPE_WITH_NAME_ALREADY_EXISTS("ROOT-SRT-002", "Service request type with name '{}' in {} language already exists"),
    EMERGENCY_FLAG_CANNOT_BE_SET_UP_TO_FALSE("ROOT-SRT-003", "Emergency flag cannot set up to false"),
    EMERGENCY_TYPE_CANNOT_BE_DELETED("ROOT-SRT-00$", "Emergency status {} cannot be deleted"),
    ;

    private final String code;
    private final String description;
}
