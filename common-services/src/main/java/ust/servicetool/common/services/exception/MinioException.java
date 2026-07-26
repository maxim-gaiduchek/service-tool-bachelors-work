package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;

@Getter
public class MinioException extends AbstractException {

    private Exception targetException;

    public MinioException(ExceptionCode exceptionCode, Exception targetException, ErrorParamDto... params) {
        super(exceptionCode, params);
        this.targetException = targetException;
    }

    public MinioException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        super(exceptionCode, params);
    }
}
