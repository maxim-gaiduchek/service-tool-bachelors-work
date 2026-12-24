package ust.servicetool.service.root.domain.customfield.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum CustomFieldExceptionCode implements ExceptionCode {

    CUSTOM_FIELD_DOES_NOT_EXIST("ROOT-CSTF-001", "Custom field with id {} does not exist"),
    CUSTOM_FIELD_IS_SPECIFIED_MORE_THAN_ONCE("ROOT-CSTF-002", "Custom field with id {} is specified more than once"),
    CUSTOM_FIELD_MUST_BE_VISIBLE_TO_CURRENT_ROLE("ROOT-CSTF-003", "Custom field must be visible to current role {}"),
    CUSTOM_FIELDS_CANNOT_BE_CHANGED_WITHOUT_CURRENT_ROLE("ROOT-CSTF-004", "Custom fields cannot be changed without current role"),
    ;

    private final String code;
    private final String description;
}
