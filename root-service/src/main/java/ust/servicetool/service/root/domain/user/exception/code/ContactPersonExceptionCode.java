package ust.servicetool.service.root.domain.user.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ContactPersonExceptionCode implements ExceptionCode {

    CONTACT_PERSON_DOES_NOT_EXIST("ROOT-CTPS-001", "Contact person with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
