package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;

public class EntityNotFoundException extends AbstractException {

    public EntityNotFoundException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        super(exceptionCode, params);
    }
}
