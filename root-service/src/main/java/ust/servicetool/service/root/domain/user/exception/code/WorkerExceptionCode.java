package ust.servicetool.service.root.domain.user.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum WorkerExceptionCode implements ExceptionCode {

    WORKER_DOES_NOT_EXIST("ROOT-WORK-001", "Worker with id {} does not exist"),
    WORKER_CANNOT_BE_GRANTED_ROLE("ROOT-WORK-002", "Worker cannot be granted non-worker role {}"),
    WORKER_HAS_NOT_GOT_ANY_ROLES("ROOT-WORK-003", "Worker has not got any roles"),
    ;

    private final String code;
    private final String description;
}
