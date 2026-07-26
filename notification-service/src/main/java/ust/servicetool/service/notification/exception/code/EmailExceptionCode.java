package ust.servicetool.service.notification.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum EmailExceptionCode implements ExceptionCode {

    EMAIL_SENDING_ERROR("NTFC-EMAIL-001", "Error sending email"),
    ;

    private final String code;
    private final String description;
}
