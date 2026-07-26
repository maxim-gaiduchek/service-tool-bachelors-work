package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;

public class AccessException extends AbstractException {

    public AccessException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        super(exceptionCode, params);
    }
}
