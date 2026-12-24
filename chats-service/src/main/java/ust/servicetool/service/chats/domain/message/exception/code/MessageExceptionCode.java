package ust.servicetool.service.chats.domain.message.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum MessageExceptionCode implements ExceptionCode {

    MESSAGE_DOES_NOT_EXIST("CHAT-MSG-001", "Message with id {} does not exist"),
    MESSAGE_CONTENT_IS_EMPTY("CHAT-MSG-002", "Message content is empty"),
    MESSAGE_IS_NOT_PROCESSED("CHAT-MSG-003", "Message with id {} is not processed"),
    MESSAGE_HISTORY_OFFSET_IS_REQUIRED("CHAT-MSG-004", "Offset is required for {} chat history"),
    ;

    private final String code;
    private final String description;
}
