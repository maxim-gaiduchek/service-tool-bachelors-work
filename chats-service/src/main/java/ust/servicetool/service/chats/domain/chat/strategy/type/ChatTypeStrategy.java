package ust.servicetool.service.chats.domain.chat.strategy.type;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;

public interface ChatTypeStrategy {

    ChatType getType();

    Chat create(ChatDto chatDto, Long creatorUserId);

    void update(Chat chat, ChatDto chatDto);
}
