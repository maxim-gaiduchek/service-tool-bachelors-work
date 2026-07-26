package ust.servicetool.service.chats.domain.message.strategy.history;


import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.message.Message;

import java.time.ZonedDateTime;
import java.util.List;

public interface ChatHistoryStrategy {

    Long MESSAGES_TO_LOAD = 20L;

    List<Message> getHistory(Chat chat, ZonedDateTime offset, Long userId);
}
