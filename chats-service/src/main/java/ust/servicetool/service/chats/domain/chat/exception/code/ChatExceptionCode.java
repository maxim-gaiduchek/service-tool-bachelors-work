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
    CHAT_IS_CLOSED("CHAT-CHAT-004", "Chat with id {} is closed"),
    PERSONAL_CHAT_MEMBERS_ARE_INVALID("CHAT-CHAT-005", "Personal chat must have exactly one member besides the creator"),
    CHAT_TITLE_CANNOT_BE_SET("CHAT-CHAT-006", "Title cannot be set for chat of type {}"),
    CHAT_MEMBERS_CANNOT_BE_ADDED("CHAT-CHAT-007", "Members cannot be added to chat of type {}"),
    GROUP_CHAT_TITLE_IS_EMPTY("CHAT-CHAT-008", "Group chat title must not be empty"),
    GROUP_CHAT_MEMBERS_ARE_EMPTY("CHAT-CHAT-009", "Group chat must have at least one member besides the creator"),
    SERVICE_REQUEST_IS_REQUIRED("CHAT-CHAT-010", "Service request is required for chat of type {}"),
    ;

    private final String code;
    private final String description;
}
