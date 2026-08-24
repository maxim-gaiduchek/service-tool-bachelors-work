package ust.servicetool.service.chats.domain.document.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum MessageDocumentExceptionCode implements ExceptionCode {

    FILE_UPLOAD_ERROR("CHAT-MSDC-001", "Error occurred while uploading message document file"),
    ;

    private final String code;
    private final String description;
}
