package ust.servicetool.service.chats.domain.message.service;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.message.Message;

import java.util.UUID;

public interface MessageProducer {

    void sendMessage(Message message, UUID temporaryId);

    void sendMessageSeen(Message message, Long userId);

    void sendMessageEdit(Message message, Chat chat);

    void sendMessageDelete(Message message, Chat chat);
}
