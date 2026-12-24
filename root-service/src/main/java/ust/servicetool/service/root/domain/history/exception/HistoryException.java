package ust.servicetool.service.root.domain.history.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.code.ExceptionCode;

public class HistoryException extends AbstractException {

    public HistoryException(ExceptionCode exceptionCode, Throwable cause, ErrorParamDto... params) {
        super(exceptionCode, params);
        initCause(cause);
    }
}
