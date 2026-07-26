package ust.servicetool.service.root.domain.general.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ServiceRequestStatusExceptionCode implements ExceptionCode {

    STATUS_DOES_NOT_EXIST("ROOT-SRS-001", "Service request status with id {} does not exist"),
    STATUS_WITH_NAME_ALREADY_EXISTS("ROOT-SRS-002", "Service request status with name '{}' in {} language already exists"),
    STATUS_WITH_FLAG_MUST_BE_ONLY_WITH_PENDING_GROUP("ROOT-SRS-003", "Only service request status with pending group can have default and emergency flags"),
    DEFAULT_FLAG_CANNOT_BE_SET_UP_TO_FALSE("ROOT-SRS-004", "Default flag cannot set up to false"),
    EMERGENCY_FLAG_CANNOT_BE_SET_UP_TO_FALSE("ROOT-SRS-005", "Emergency flag cannot set up to false"),
    DEFAULT_OR_EMERGENCY_STATUS_CANNOT_BE_DELETED("ROOT-SRS-006", "Default or emergency status {} cannot be deleted"),
    ;

    private final String code;
    private final String description;
}
