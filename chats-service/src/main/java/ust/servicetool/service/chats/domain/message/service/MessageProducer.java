package ust.servicetool.service.chats.domain.message.service;

import ust.servicetool.service.chats.domain.message.Message;

import java.util.UUID;

public interface MessageProducer {

    void sendMessage(UUID messageId);

    void sendMessage(UUID messageId, UUID temporaryId);

    void sendMessage(Message message);

    void sendMessage(Message message, UUID temporaryId);

    void sendMessageSeen(UUID messageId, Long userId);

    void sendMessageSeen(Message message, Long userId);

    void sendMessageEdit(UUID messageId);

    void sendMessageEdit(Message message);

    void sendMessageDelete(UUID messageId, UUID chatId);
}
