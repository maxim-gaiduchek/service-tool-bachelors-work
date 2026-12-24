package ust.servicetool.service.chats.domain.document.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@RequiredArgsConstructor
@Getter
public enum MessageDocumentExceptionCode implements ExceptionCode {

    FILE_UPLOAD_ERROR("CHAT-MSDC-001", "Error occurred while uploading message document file"),
    TOO_MANY_DOCUMENTS("CHAT-MSDC-002", "Message can contain at most {} documents"),
    DOCUMENT_IS_TOO_LARGE("CHAT-MSDC-003", "Document {} exceeds the maximum size of {} bytes"),
    DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED("CHAT-MSDC-004", "Document {} has content type {} not allowed for {} documents"),
    DOCUMENT_DOES_NOT_EXIST("CHAT-MSDC-005", "Document with id {} does not exist in message with id {}"),
    DOCUMENT_IS_NOT_UPLOADED_IN_PARTS("CHAT-MSDC-006", "Document with id {} is not uploaded in parts"),
    DOCUMENT_IS_ALREADY_UPLOADED("CHAT-MSDC-007", "Document with id {} is already uploaded"),
    ;

    private final String code;
    private final String description;
}
