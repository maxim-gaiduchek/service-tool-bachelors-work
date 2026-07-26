package ust.servicetool.common.services.exception;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
public class AbstractException extends RuntimeException {

    private final ExceptionCode exceptionCode;
    private final ErrorParamDto[] params;

    public AbstractException(ExceptionCode exceptionCode, ErrorParamDto... params) {
        this.exceptionCode = exceptionCode;
        this.params = params;
    }
}
