package ust.servicetool.service.root.domain.unit.attachment.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AttachmentExceptionCode implements ExceptionCode {

    ATTACHMENT_DOES_NOT_EXIST("ROOT-TCAT-001", "Truck attachment with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
