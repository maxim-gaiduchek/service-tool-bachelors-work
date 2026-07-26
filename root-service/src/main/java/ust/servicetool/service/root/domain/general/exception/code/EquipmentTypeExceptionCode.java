package ust.servicetool.service.root.domain.general.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum EquipmentTypeExceptionCode implements ExceptionCode {

    EQUIPMENT_TYPE_DOES_NOT_EXIST("ROOT-EQTP-001", "Equipment type with id {} does not exist"),
    EQUIPMENT_TYPE_WITH_NAME_ALREADY_EXISTS("ROOT-EQTP-002", "Equipment type with name '{}' in {} language already exists"),
    ;

    private final String code;
    private final String description;
}
