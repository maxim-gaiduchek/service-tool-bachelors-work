package ust.servicetool.service.root.domain.general.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum ModelExceptionCode implements ExceptionCode {

    MODEL_DOES_NOT_EXIST("ROOT-MODL-001", "Model with id {} does not exist"),
    MODEL_WITH_NAME_ALREADY_EXISTS("ROOT-MODL-002", "Model with name '{}' of manufacturer {} already exists"),
    MODEL_IS_NOT_FOR_UNIT_TYPE("ROOT-MODL-003", "Model {} cannot be used for unit type {}"),
    MODEL_MANUFACTURER_UNIT_TYPE_CANNOT_BE_CHANGED("ROOT-MODL-004",
            "Model {} cannot be moved to manufacturer {} of another unit type"),
    ;

    private final String code;
    private final String description;
}
