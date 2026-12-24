package ust.servicetool.service.root.domain.contract.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ContractExceptionCode implements ExceptionCode {

    CONTRACT_DOES_NOT_EXIST("ROOT-CNTR-001", "Contract with id {} does not exist"),
    CONTRACT_END_CANNOT_BE_BEFORE_START("ROOT-CNTR-002", "Contract end date cannot be before start ({} < {})"),
    CONTRACT_HAS_BEEN_ENDED("ROOT-CNTR-003", "Contract {} has already been ended on {}"),
    UNIT_IS_ALREADY_ATTACHED_TO_CONTRACT("ROOT-CNTR-004", "Unit {} is already attached to contract {}"),
    UNIT_TYPE_IS_NOT_CONTRACTABLE("ROOT-CNTR-005", "Unit {} cannot be attached to a contract because of its type"),
    CONTRACT_WITH_NUMBER_ALREADY_EXISTS("ROOT-CNTR-006", "Contract with number {} already exists"),
    UNIT_LOCATION_COMPANY_DIFFERS_FROM_CONTRACT("ROOT-CNTR-007", "Unit {} is located at another company than contract {}"),
    ;

    private final String code;
    private final String description;
}
