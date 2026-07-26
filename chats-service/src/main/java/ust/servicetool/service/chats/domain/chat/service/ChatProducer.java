package ust.servicetool.service.chats.domain.chat.service;

import ust.servicetool.service.chats.domain.chat.Chat;

public interface ChatProducer {

    void sendUpdate(Chat chat);

    void sendUpdate(Chat chat, Long userId);
}
