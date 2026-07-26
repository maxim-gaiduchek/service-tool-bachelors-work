package ust.servicetool.service.root.domain.general.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ManufacturerExceptionCode implements ExceptionCode {

    MANUFACTURER_DOES_NOT_EXIST("ROOT-MNFC-001", "Manufacturer with id {} does not exist"),
    MANUFACTURER_WITH_NAME_ALREADY_EXISTS("ROOT-MNFC-002", "Manufacturer with name '{}' for unit type {} already exists"),
    ;

    private final String code;
    private final String description;
}
