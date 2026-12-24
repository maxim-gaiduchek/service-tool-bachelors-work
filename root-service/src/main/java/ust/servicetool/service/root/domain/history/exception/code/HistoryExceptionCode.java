package ust.servicetool.service.root.domain.history.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum HistoryExceptionCode implements ExceptionCode {

    HISTORY_DOES_NOT_EXIST("ROOT-HIST-001", "History with id {} does not exist"),
    HISTORY_CANNOT_BE_SAVED("ROOT-HIST-002", "History cannot be saved, the action was cancelled"),
    ;

    private final String code;
    private final String description;
}
