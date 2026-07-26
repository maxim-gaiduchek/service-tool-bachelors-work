package ust.servicetool.service.root.domain.location.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum RegionExceptionCode implements ExceptionCode {

    REGION_DOES_NOT_EXIST("ROOT-REG-001", "Region with id {} does not exist"),
    REGION_WITH_NAME_ALREADY_EXISTS("ROOT-REG-002", "Region with name '{}' already exists"),
    ;

    private final String code;
    private final String description;
}
