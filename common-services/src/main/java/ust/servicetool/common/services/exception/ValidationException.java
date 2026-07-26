package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;

public class ValidationException extends AbstractException {

    public ValidationException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        super(exceptionCode, params);
    }
}
