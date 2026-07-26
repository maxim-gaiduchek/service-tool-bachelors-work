package ust.servicetool.service.root.domain.unit.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum UnitExceptionCode implements ExceptionCode {

    UNIT_DOES_NOT_EXIST("ROOT-UNIT-001", "Unit with id {} does not exist"),
    UNIT_SERIAL_NUMBER_ALREADY_EXISTS("ROOT-UNIT-002", "Unit with serial number {} already exists"),
    ;

    private final String code;
    private final String description;
}
