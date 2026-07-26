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
    NEW_CONTRACT_IS_CONFLICTING_WITH_ANOTHER("ROOT-CNTR-004", "New contract is conflicting with contract {}"),
    CONTRACT_IS_CONFLICTING_WITH_ANOTHER("ROOT-CNTR-005", "Contract {} is conflicting with contract {}"),
    CONTRACT_CANNOT_BE_CREATED_FOR_UNIT_TYPE("ROOT-CNTR-006", "Contract cannot be created for unit {} with type {}"),
    ACTIVE_CONTACT_FOR_UNIT_DOES_NOT_EXIST("ROOT-CNTR-007", "Active contract for unit with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
