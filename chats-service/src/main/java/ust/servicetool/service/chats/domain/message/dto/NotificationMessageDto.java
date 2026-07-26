package ust.servicetool.service.chats.domain.message.dto;

import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder(toBuilder = true)
public class NotificationMessageDto {

    private UUID id;
    private ChatDto chat;
    private ChatMemberDto sender;
    private MessageType type;
    private String content;
    private MessageActionType actionType;
}
