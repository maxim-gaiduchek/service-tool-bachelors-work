package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;

@Getter
public class FileStorageException extends AbstractException {

    private Exception targetException;

    public FileStorageException(ExceptionCode exceptionCode, Exception targetException, ErrorParamDto... params) {
        super(exceptionCode, params);
        this.targetException = targetException;
    }

    public FileStorageException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        super(exceptionCode, params);
    }
}
