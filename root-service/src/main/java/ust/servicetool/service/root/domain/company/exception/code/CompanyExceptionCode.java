package ust.servicetool.service.root.domain.company.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CompanyExceptionCode implements ExceptionCode {

    COMPANY_DOES_NOT_EXIST("ROOT-COM-001", "Company with id {} does not exist"),
    COMPANY_WITH_NAME_ALREADY_EXISTS("ROOT-COM-002", "Company with name '{}' already exists"),
    ;

    private final String code;
    private final String description;
}
