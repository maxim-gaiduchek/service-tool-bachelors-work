package ust.servicetool.service.root.domain.unit.forklift.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ForkliftExceptionCode implements ExceptionCode {

    FORKLIFT_DOES_NOT_EXIST("ROOT-FKLT-001", "Forklift with id {} does not exist"),
    COMPONENT_IS_ALREADY_USED("ROOT-FKLT-002", "Forklift component {} is already attached to forklift {}"),
    ;

    private final String code;
    private final String description;
}
