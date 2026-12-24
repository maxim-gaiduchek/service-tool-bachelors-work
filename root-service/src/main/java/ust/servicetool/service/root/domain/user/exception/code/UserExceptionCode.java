package ust.servicetool.service.root.domain.user.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum UserExceptionCode implements ExceptionCode {

    USER_DOES_NOT_EXIST("ROOT-USER-001", "User with id {} does not exist"),
    USER_WITH_ROLE_DOES_NOT_EXIST("ROOT-USER-002", "User with id {} and role {} does not exist"),
    USER_CURRENT_ROLE_CANNOT_BE_CHANGED("ROOT-USER-003", "User {} cannot change current role to {} because the user has not been granted this role"),
    LOGIN_OR_PASSWORD_ARE_EMPTY("ROOT-USER-004", "Login or password are empty"),
    USER_IS_DELETED("ROOT-USER-005", "User {} is deleted"),
    USER_CANNOT_DELETE_THEMSELVES("ROOT-USER-006", "User {} cannot delete themselves"),
    ;

    private final String code;
    private final String description;
}
