package ust.servicetool.service.chats.domain.chat.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ChatMemberExceptionCode implements ExceptionCode {

    CHAT_MEMBER_DOES_NOT_EXIST("CHAT-CHM-001", "Chat member with id {} does not exist"),
    ;

    private final String code;
    private final String description;
}
