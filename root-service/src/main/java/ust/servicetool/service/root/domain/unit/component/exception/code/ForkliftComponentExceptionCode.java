package ust.servicetool.service.root.domain.unit.component.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ForkliftComponentExceptionCode implements ExceptionCode {

    FORKLIFT_COMPONENT_DOES_NOT_EXIST("ROOT-FKCM-001", "Forklift component with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
