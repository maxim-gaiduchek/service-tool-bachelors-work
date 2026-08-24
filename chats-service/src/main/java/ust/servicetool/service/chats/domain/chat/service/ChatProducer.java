package ust.servicetool.service.chats.domain.chat.service;

import ust.servicetool.service.chats.domain.chat.Chat;

import java.util.UUID;

public interface ChatProducer {

    void sendUpdate(UUID chatId);

    void sendUpdateByMessageId(UUID messageId);

    void sendUpdate(Chat chat);

    void sendUpdate(UUID chatId, Long userId);

    void sendUpdateByMessageId(UUID messageId, Long userId);

    void sendUpdate(Chat chat, Long userId);
}
