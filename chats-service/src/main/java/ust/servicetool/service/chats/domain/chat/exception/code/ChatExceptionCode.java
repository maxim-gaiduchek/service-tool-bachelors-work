package ust.servicetool.service.chats.domain.chat.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ChatExceptionCode implements ExceptionCode {

    CHAT_DOES_NOT_EXIST("CHAT-CHAT-001", "Chat with id {} does not exist"),
    SERVICE_REQUEST_CHAT_ALREADY_EXISTS("CHAT-CHAT-002", "Chat for service request with id {} already exists"),
    SERVICE_REQUEST_CHAT_DOES_NOT_EXIST("CHAT-CHAT-003", "Chat for service request with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
